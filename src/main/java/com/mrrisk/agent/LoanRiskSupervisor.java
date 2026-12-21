package com.mrrisk.agent;

import com.mrrisk.ai.AiRiskAdvisor;
import com.mrrisk.model.*;
import com.mrrisk.service.LoanMath;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LoanRiskSupervisor {
    private final StatementRiskAgent statementAgent;
    private final EquityRiskAgent equityAgent;
    private final AiRiskAdvisor aiRiskAdvisor;
    @Value("${mrrisk.risk.bank-weight:0.65}") private double bankWeight;
    @Value("${mrrisk.risk.equity-weight:0.35}") private double equityWeight;

    public LoanRiskSupervisor(StatementRiskAgent statementAgent, EquityRiskAgent equityAgent, AiRiskAdvisor aiRiskAdvisor) {
        this.statementAgent=statementAgent; this.equityAgent=equityAgent; this.aiRiskAdvisor=aiRiskAdvisor;
    }

    public LoanRiskResponse assessRisk(BankStatementData bankStatementData, EquityStatementData equityStatementData, LoanRequest request,
                                   BigDecimal resolvedRate, int resolvedTenure) {
        BigDecimal emi=request.monthlyEmi()!=null?request.monthlyEmi():LoanMath.emi(request.loanAmount(),resolvedRate,resolvedTenure);

        StatementRiskResult bank = statementAgent.assessRisk(bankStatementData,request.loanAmount(),emi, request.loanType());
        EquityRiskResult equity = equityAgent.assessRisk(equityStatementData,request.loanAmount());

        double totalWeight=bankWeight+equityWeight;
        double combined=(bank.riskScore()*bankWeight+equity.riskScore()*equityWeight)/totalWeight;
        // Missing H2 stock-master rows must never be interpreted as a low-risk portfolio.
        if(!equity.marketDataComplete()) combined=Math.max(8.0,combined);
        int ruleBasedOverall=LoanMath.clampScore(combined);
        int overall=ruleBasedOverall;
        String guidance = overall<=3 ? "LOWER_RISK_PROFILE — continue with normal underwriting and verification."
                : overall<=5 ? "MODERATE_RISK_PROFILE — review income stability, obligations and collateral/liquidity evidence."
                : overall<=7 ? "ELEVATED_RISK_PROFILE — enhanced underwriting and affordability checks recommended."
                : "HIGH_RISK_PROFILE — material affordability or asset-coverage concerns; manual credit review required.";
        try {
            String evidence = "loanPrincipal=" + request.loanAmount() + ", proposedEmi=" + emi
                    + ", annualInterestRate=" + resolvedRate + ", tenureMonths=" + resolvedTenure
                    + ", statementRiskScore=" + bank.riskScore() + ", statementSummary=" + bank.briefSummary()
                    + ", statementFindings=" + bank.keyFindings()
                    + ", equityRiskScore=" + equity.riskScore() + ", equitySummary=" + equity.briefSummary()
                    + ", equityFindings=" + equity.keyFindings()
                    + ", equityMarketDataComplete=" + equity.marketDataComplete()
                    + ", deterministicCombinedScore=" + ruleBasedOverall;
            AiRiskOpinion ai = aiRiskAdvisor.review("LoanRiskSupervisor, a senior multi-agent credit-risk synthesis agent",
                    evidence,
                    "Synthesize the specialist bank and equity findings into one overall 1-10 risk score. Weigh sustainable EMI affordability and liquidity against stressed equity coverage, market-cap mix and disclosed uncertainty. Do not double-count the same asset as both bank savings and equity holdings. If equity market data is incomplete, do not recommend a low-risk result. Return an evidence-based rationale and underwriting guidance; never issue an automatic approval or rejection.");
            overall=LoanMath.blendWithAi(ruleBasedOverall, ai.riskScore(), 0.50);
            guidance = (ai.guidance()==null || ai.guidance().isBlank() ? guidance : ai.guidance())
                    + " AI synthesis: " + ai.rationale()
                    + " [rule-based=" + ruleBasedOverall + "/10; AI synthesis=" + ai.riskScore() + "/10; blended=" + overall + "/10]";
        } catch (Exception aiError) {
            guidance += " AI supervisor synthesis was unavailable; deterministic weighted score retained: " + aiError.getMessage();
        }
        if(!equity.marketDataComplete()) overall=Math.max(8,overall);
        List<String> caveats=List.of(
                "This is a decision-support screening score, not a credit approval or rejection recommendation.",
                "Equity prices and stored upside/downside scenarios are uncertain; the estimated minimum is not a guaranteed liquidation value.",
                "AI outputs are blended with deterministic Java evidence calculations. The LLM can misinterpret extracted records; verify salary, existing EMIs, debts, account ownership and statement completeness.",
                "If an AI review call fails, the corresponding deterministic score is retained and the response findings disclose the fallback.",
                "Market-cap category, rating, strength and scenario percentages are read from the product H2 stock master. Their source methodology, correctness and freshness must be governed and audited by the product.",
                "Do not use this score as the sole basis for lending. Apply fair-lending, privacy, consent, explainability and human-review controls.");
        return new LoanRiskResponse("mr-risk",Instant.now(),request.loanAmount(),resolvedRate,resolvedTenure,emi,overall,
                LoanMath.band(overall),guidance,bank.riskScore(),equity.riskScore(),bank,equity,caveats,"mr-risk-score-v1");
    }
}
