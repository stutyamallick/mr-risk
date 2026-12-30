package com.mrrisk.service;

import com.mrrisk.records.loanRiskAssessment.AssessmentContext;
import com.mrrisk.records.loanRiskAssessment.LoanApplication;
import com.mrrisk.records.loanRiskAssessment.LoanRiskAssessment;
import com.mrrisk.records.loanRiskAssessment.RiskOpinion;
import com.mrrisk.records.reports.FinancialAnalysisReport;
import com.mrrisk.records.statementAnalysis.FinancialAnalysis;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.mrrisk.records.PromptsConstants.LOAN_RISK_ASSESSMENT_INSTRUCTIONS;

@Service
public class LoanRiskAssessmentService {

    private final ChatClient chatClient;

    public LoanRiskAssessmentService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public LoanRiskAssessment assessLoanRisk(
            FinancialAnalysisReport report,
            LoanApplication loan) {

        FinancialAnalysis bank =
                report.bankStatementAnalyses().get(0);

        BigDecimal salary =
                zero(bank.salaryProfile().currentMonthlySalary());

        if (salary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Current regular salary is unavailable.");
        }

        BigDecimal emi = loan.proposedEmi();

        BigDecimal totalExpenses =
                zero(bank.summary().totalGenuineExpenses());

        BigDecimal totalMonths =
                BigDecimal.valueOf(bank.statementMonths());

        BigDecimal rent =
                zero(bank.summary().averageMonthlyRent());

        boolean homeLoan = isHomeLoan(loan.loanType());

        BigDecimal adjustedTotalExpenses = totalExpenses;

        if (homeLoan)
            adjustedTotalExpenses = adjustedTotalExpenses.subtract(rent.multiply(totalMonths)).max(BigDecimal.ZERO);

        BigDecimal totalRedemptionConsumed =
                bank.monthlyBreakdown().stream()
                        .map(m -> zero(m.estimatedRedemptionConsumed()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal realizedTradingProfit =
                zero(report.equityProfitLoss().realizedProfitLoss());

        BigDecimal tradingProfitAdjustment =
                realizedTradingProfit.min(totalRedemptionConsumed)
                        .max(BigDecimal.ZERO);

        BigDecimal adjustedExpensesAfterTrading =
                adjustedTotalExpenses.subtract(tradingProfitAdjustment)
                        .max(BigDecimal.ZERO);

        BigDecimal adjustedExpenseTotal = BigDecimal.ZERO;

        for (var month : bank.monthlyBreakdown()) {

            BigDecimal historicalSalary = zero(month.regularSalary());

            BigDecimal monthlyExpense = zero(month.totalExpenses());

            if (homeLoan)
                monthlyExpense = monthlyExpense.subtract(zero(month.rent())).max(BigDecimal.ZERO);

            if (historicalSalary.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal factor = salary.divide(historicalSalary, 6, RoundingMode.HALF_UP);

                monthlyExpense = monthlyExpense.multiply(factor);
            }

            adjustedExpenseTotal =
                    adjustedExpenseTotal.add(monthlyExpense);
        }

        adjustedExpenseTotal = adjustedExpenseTotal
                .subtract(tradingProfitAdjustment)
                .max(BigDecimal.ZERO);

        BigDecimal adjustedMonthlyExpenses =
                adjustedExpenseTotal.divide(totalMonths, 2, RoundingMode.HALF_UP);

        BigDecimal monthlySavings = salary.subtract(adjustedMonthlyExpenses);

        BigDecimal postEmiSurplus = monthlySavings.subtract(emi);

        BigDecimal savingsToEmiRatio = ratio(monthlySavings, emi);

        var assets = report.assets();

        BigDecimal providentFund = zero(assets.providentFundValue());

        BigDecimal mutualFunds = zero(assets.mutualFundValue());

        BigDecimal equity = zero(assets.equityValue());

        BigDecimal bankBalance = zero(assets.bankBalance());

        BigDecimal surrenderValue = zero(report.insurance().totalSurrenderValue());

        BigDecimal totalAssets = providentFund
                .add(mutualFunds)
                .add(equity)
                .add(bankBalance)
                .add(surrenderValue);

        BigDecimal monthlyRequiredAmount = adjustedMonthlyExpenses.add(emi);

        BigDecimal sixMonthRequirement = monthlyRequiredAmount.multiply(BigDecimal.valueOf(6));

        BigDecimal runwayRatio = ratio(totalAssets, sixMonthRequirement);

        BigDecimal runwayMonths = BigDecimal.ZERO;

        if (monthlyRequiredAmount.compareTo(BigDecimal.ZERO) > 0)
            runwayMonths = totalAssets.divide(monthlyRequiredAmount, 2, RoundingMode.HALF_UP);


        BigDecimal runwayShortfall = sixMonthRequirement.subtract(totalAssets).max(BigDecimal.ZERO);

        BigDecimal loanAmount = loan.loanAmount();

        BigDecimal requiredInsuranceCover = loanAmount.subtract(totalAssets).max(BigDecimal.ZERO);

        BigDecimal sumAssured = zero(report.insurance().totalSumAssured());

        BigDecimal insuranceCoverageRatio = ratio(sumAssured, requiredInsuranceCover);

        BigDecimal insuranceShortfall = requiredInsuranceCover.subtract(sumAssured).max(BigDecimal.ZERO);

        BigDecimal assetToLoanRatio = ratio(totalAssets, loanAmount);

        AssessmentContext context = new AssessmentContext(
                loan.loanType(),
                loanAmount,
                loan.proposedEmi(),
                loan.tenureMonths(),

                salary,
                adjustedMonthlyExpenses,
                monthlySavings,
                postEmiSurplus,
                savingsToEmiRatio,

                totalRedemptionConsumed,
                realizedTradingProfit,
                tradingProfitAdjustment,

                providentFund,
                mutualFunds,
                equity,
                bankBalance,
                surrenderValue,
                totalAssets,
                assetToLoanRatio,

                sixMonthRequirement,
                runwayMonths,
                runwayRatio,
                runwayShortfall,

                sumAssured,
                requiredInsuranceCover,
                insuranceCoverageRatio,
                insuranceShortfall,

                homeLoan,
                bank.salaryProfile().latestSalaryProvisional(),
                report.warnings()
        );

        RiskOpinion opinion = getRiskOpinion(context);

        int score = Math.max(1, Math.min(10, opinion.riskScore()));

        return new LoanRiskAssessment(
                score,
                getRiskCategory(score),
                salary,
                adjustedMonthlyExpenses,
                monthlySavings,
                postEmiSurplus,
                emi,
                savingsToEmiRatio,
                totalAssets,
                sixMonthRequirement,
                runwayMonths,
                runwayRatio,
                runwayShortfall,
                sumAssured,
                requiredInsuranceCover,
                insuranceCoverageRatio,
                insuranceShortfall,
                tradingProfitAdjustment,
                opinion.assessment(),
                opinion.riskFactors(),
                opinion.positiveFactors()
        );
    }

    private RiskOpinion getRiskOpinion(AssessmentContext context) {

        return chatClient.prompt()
                .system(LOAN_RISK_ASSESSMENT_INSTRUCTIONS)
                .user(u -> u.text("""
                        Evaluate the loan application using the
                        following calculated financial metrics.

                        FINANCIAL ASSESSMENT:
                        {context}

                        Return the risk score as a whole integer
                        between 1 and 10.
                        """)
                        .param("context", context))
                .call()
                .entity(RiskOpinion.class);
    }

    private boolean isHomeLoan(String type) {
        return type != null && type.toUpperCase().contains("HOME");
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal ratio(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO;

        return zero(numerator).divide(denominator, 4, RoundingMode.HALF_UP);
    }

    private String getRiskCategory(int score) {
        if (score <= 3) return "LOW";
        if (score <= 5) return "MODERATE";
        if (score <= 7) return "HIGH";
        return "VERY_HIGH";
    }

}
