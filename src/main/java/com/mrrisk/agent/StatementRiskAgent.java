package com.mrrisk.agent;

import com.mrrisk.model.BankStatementData;
import com.mrrisk.model.BankTransaction;
import com.mrrisk.model.StatementRiskResult;
import com.mrrisk.service.LoanMath;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;

import org.springframework.stereotype.Component;

@Component
public class StatementRiskAgent {

    public StatementRiskResult assessRisk(BankStatementData statement, BigDecimal loanAmount, BigDecimal proposedEmi) {

        if (statement.transactions() == null || statement.transactions().isEmpty())
            throw new IllegalArgumentException("No bank transactions could be extracted.");

        Map<YearMonth, MonthTotals> months = new TreeMap<>();
        BigDecimal lastBalance = statement.closingBalance();

        for (BankTransaction tx : statement.transactions()) {
            if (tx.date() == null || tx.amount() == null || tx.direction() == null)
                continue;
            YearMonth month = YearMonth.from(tx.date());
            MonthTotals m = months.computeIfAbsent(month, ignored -> new MonthTotals());
            String direction = tx.direction().trim().toUpperCase(Locale.ROOT);
            String category = tx.category() == null ? "OTHER" : tx.category().trim().toUpperCase(Locale.ROOT);
            String transfer = tx.accountTransferHint() == null ? "UNKNOWN" : tx.accountTransferHint().trim().toUpperCase(Locale.ROOT);
            boolean ownTransfer = transfer.equals("OWN_ACCOUNT");
            boolean saving = category.equals("INVESTMENT") || category.equals("SAVINGS") || category.equals("INVESTMENT_TRANSFER");

            if (direction.equals("CREDIT")) {
                if (!ownTransfer) m.income = m.income.add(tx.amount());
            } else if (direction.equals("DEBIT")) {
                if (saving) m.investments = m.investments.add(tx.amount());
                else if (!ownTransfer) m.outflow = m.outflow.add(tx.amount());
            }
        }

        BigDecimal totalIncome = BigDecimal.ZERO, totalOutflow = BigDecimal.ZERO, totalInvestments = BigDecimal.ZERO, totalSavingCapacity = BigDecimal.ZERO;
        int positiveMonths = 0;
        for (MonthTotals m : months.values()) {
            BigDecimal capacity = m.income.subtract(m.outflow);
            if (capacity.signum() > 0) positiveMonths++;
            totalIncome = totalIncome.add(m.income);
            totalOutflow = totalOutflow.add(m.outflow);
            totalInvestments = totalInvestments.add(m.investments);
            totalSavingCapacity = totalSavingCapacity.add(capacity);
        }
        int monthCount = months.size();
        BigDecimal avgIncome = divide(totalIncome, monthCount);
        BigDecimal avgOutflow = divide(totalOutflow, monthCount);
        BigDecimal avgInvestments = divide(totalInvestments, monthCount);
        BigDecimal avgSavings = divide(totalSavingCapacity, monthCount);

        boolean closingBalanceMissing = lastBalance == null;
        if (lastBalance == null) lastBalance = BigDecimal.ZERO;
        BigDecimal emiCoverage = proposedEmi.signum() == 0 ? BigDecimal.ZERO : avgSavings.divide(proposedEmi, 4, RoundingMode.HALF_UP);
        BigDecimal balanceCoverage = loanAmount.signum() == 0 ? BigDecimal.ZERO : lastBalance.divide(loanAmount, 4, RoundingMode.HALF_UP);

        double emiRisk = ratioRisk(emiCoverage.doubleValue(), new double[]{0.0, 0.25, 0.50, 0.75, 1.0}, new double[]{10, 8, 6, 4, 2});
        double balanceRisk = ratioRisk(balanceCoverage.doubleValue(), new double[]{0.0, 0.10, 0.25, 0.50, 1.0}, new double[]{10, 9, 7, 5, 2});
        double consistency = monthCount == 0 ? 10 : 10.0 * (1.0 - ((double) positiveMonths / monthCount));

        double bankRisk = 0.60 * emiRisk + 0.25 * balanceRisk + 0.15 * consistency;
        int ruleScore = LoanMath.clampScore(bankRisk);

        List<String> findings = new ArrayList<>();
        findings.add("Analysed " + monthCount + " statement month(s); latest closing balance: " + lastBalance + ".");
        findings.add("Average monthly income: " + avgIncome + "; average monthly non-investment outflow: " + avgOutflow + ".");
        findings.add("Average monthly investment contributions counted as savings: " + avgInvestments + "; total monthly savings capacity: " + avgSavings + ".");

        if (closingBalanceMissing)
            findings.add("Closing balance was not extractable and was conservatively treated as zero.");
        findings.add("Savings-capacity / proposed-EMI coverage: " + emiCoverage + "x; bank-balance / loan-principal coverage: " + balanceCoverage + "x.");

        if (positiveMonths < monthCount)
            findings.add((monthCount - positiveMonths) + " month(s) had non-positive estimated savings capacity.");

        int score = ruleScore;
        String summary = "Across " + monthCount + " month(s), estimated monthly savings capacity is " + avgSavings + " against a proposed EMI of " + proposedEmi + ". Latest bank balance is " + lastBalance + ". Statement risk: " + LoanMath.band(score) + " (" + score + "/10).";

        return new StatementRiskResult(score, LoanMath.band(score), avgIncome, avgOutflow, avgInvestments, avgSavings, proposedEmi,
                emiCoverage, lastBalance, balanceCoverage, monthCount, positiveMonths, findings, summary);
    }

    private static BigDecimal divide(BigDecimal a, int n) {
        return n == 0 ? BigDecimal.ZERO : a.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
    }

    private static double ratioRisk(double value, double[] thresholds, double[] scores) {
        for (int i = 0; i < thresholds.length; i++)
            if (value <= thresholds[i])
                return scores[i];

        return 1.0;
    }

    private static class MonthTotals {
        BigDecimal income = BigDecimal.ZERO, outflow = BigDecimal.ZERO, investments = BigDecimal.ZERO;
    }
}
