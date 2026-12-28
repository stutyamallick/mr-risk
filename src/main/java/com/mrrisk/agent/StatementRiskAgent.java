package com.mrrisk.agent;

import com.mrrisk.model.BankStatementData;
import com.mrrisk.model.BankTransaction;
import com.mrrisk.model.StatementRiskResult;
import com.mrrisk.service.LoanMath;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;

import org.springframework.stereotype.Component;

@Component
public class StatementRiskAgent {

    public StatementRiskResult assessRisk(
            BankStatementData statement,
            BigDecimal loanAmount,
            BigDecimal proposedEmi,
            String loanType
    ) {
        if (statement.transactions() == null || statement.transactions().isEmpty())
            throw new IllegalArgumentException("No bank transactions could be extracted.");

        YearMonth firstMonth = null;
        YearMonth lastMonth = null;
        for (BankTransaction tx : statement.transactions()) {
            if (tx.date() == null || tx.amount() == null || tx.direction() == null)
                continue;
            YearMonth month = YearMonth.from(tx.date());
            if (firstMonth == null || month.isBefore(firstMonth)) firstMonth = month;
            if (lastMonth == null || month.isAfter(lastMonth)) lastMonth = month;
        }

        int monthCount = firstMonth == null ? 0 : Math.toIntExact(ChronoUnit.MONTHS.between(firstMonth, lastMonth) + 1);
        Map<YearMonth, MonthTotals> months = new TreeMap<>();
        if(firstMonth != null){
            for (YearMonth month = firstMonth; !month.isAfter(lastMonth); month = month.plusMonths(1))
                months.put(month, new MonthTotals());
        }
        BigDecimal lastBalance = statement.closingBalance();

        // ---- Begin RENT detection ----
        List<BigDecimal> candidateRents = new ArrayList<>();

        for (BankTransaction tx : statement.transactions()) {
            // This is robust: scans for category, or narration hint
            String category = tx.category() == null ? "" : tx.category().toLowerCase(Locale.ROOT);
            String desc = tx.description() == null ? "" : tx.description().toLowerCase(Locale.ROOT);
            boolean rentLike = category.contains("rent")
                    || desc.contains("rent")
                    || desc.contains("room rent");
            if (rentLike && tx.direction() != null && tx.direction().toUpperCase().contains("DEBIT")) {
                // Only nonzero rent
                if (tx.amount() != null && tx.amount().compareTo(BigDecimal.ZERO) > 0) {
                    candidateRents.add(tx.amount());
                }
            }
        }
        // Compute mode or median rent over the statement period
        BigDecimal detectedMonthlyRent = null;
        if (candidateRents.size() > 0) {
            // Option 1: mode (most frequent value)
            Map<BigDecimal, Integer> rentFreq = new HashMap<>();
            for (BigDecimal amt : candidateRents)
                rentFreq.put(amt, rentFreq.getOrDefault(amt, 0) + 1);
            int max = rentFreq.values().stream().mapToInt(freq -> freq).filter(freq -> freq >= 0).max().orElse(0);
            List<BigDecimal> mostCommon = rentFreq.entrySet().stream()
                    .filter(e -> e.getValue() == max)
                    .map(Map.Entry::getKey)
                    .sorted()
                    .toList();
            detectedMonthlyRent = mostCommon.get(0); // pick the lowest if tie
        } else {
            detectedMonthlyRent = BigDecimal.ZERO;
        }
        // ---- End RENT detection ----

        // --- Populate monthly totals (remove rent from outflow if needed) ---
        BigDecimal occasionalOutflow = BigDecimal.ZERO;
        Map<String, BigDecimal> categoryOutFlow = new TreeMap<>();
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
            boolean occasional = "OCCASIONAL".equalsIgnoreCase(tx.recurrence());

            // Rent-skipping for home loan logic (for non-investment outflow)
            boolean isRentTx = false;
            if (category.contains("RENT") ||
                    (tx.description() != null && tx.description().toUpperCase(Locale.ROOT).contains("RENT"))) {
                isRentTx = true;
            }

            if (direction.equals("CREDIT")) {
                if (!ownTransfer) m.income = m.income.add(tx.amount());
            } else if (direction.equals("DEBIT")) {
                if (saving) m.investments = m.investments.add(tx.amount());
                else if (!ownTransfer) {
                    // On home loans, do NOT count rent as outflow for risk
                    if ("HOME".equalsIgnoreCase(loanType) && isRentTx) {
                        // skip it in risk outflow
                    } else {
                        categoryOutFlow.merge(category, tx.amount(), BigDecimal::add);
                        if(occasional) occasionalOutflow = occasionalOutflow.add(tx.amount());
                        else m.outflow = m.outflow.add(tx.amount());
                    }
                }
            }
        }

        BigDecimal totalIncome = BigDecimal.ZERO, totalOutflow = BigDecimal.ZERO, totalInvestments = BigDecimal.ZERO;
        BigDecimal totalSavingCapacity = BigDecimal.ZERO;
        int positiveMonths = 0;
        BigDecimal monthlyOccasionalOutflow = divide(occasionalOutflow, monthCount);
        for (MonthTotals m : months.values()) {
            BigDecimal capacity = m.income.subtract(m.outflow).subtract(monthlyOccasionalOutflow);
            if (capacity.signum() > 0) positiveMonths++;
            totalIncome = totalIncome.add(m.income);
            totalOutflow = totalOutflow.add(m.outflow);
            totalInvestments = totalInvestments.add(m.investments);
            totalSavingCapacity = totalSavingCapacity.add(capacity);
        }
        totalOutflow = totalOutflow.add(occasionalOutflow);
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

        for (Map.Entry<String, BigDecimal> entry : categoryOutFlow.entrySet())
            findings.add("Average monthly " + entry.getKey() + " outflow: " + divide(entry.getValue(), monthCount) + ".");
        if(occasionalOutflow.signum() > 0)
            findings.add("Occasional/infrequent outflows totaling " + occasionalOutflow + " were spear across " + monthCount +
                    " observed statement month(s) (" + monthlyOccasionalOutflow + " per month).");

        if (detectedMonthlyRent != null && detectedMonthlyRent.signum() > 0)
            findings.add("Detected regular rent payment: " + detectedMonthlyRent + " per month. " +
                    ("HOME".equalsIgnoreCase(loanType) ? "Rent excluded from disposable outflow on risk assessment as it will cease after buying a house." :
                            "Rent included as a recurring expense."));

        if (closingBalanceMissing)
            findings.add("Closing balance was not extractable and was conservatively treated as zero.");
        findings.add("Savings-capacity / proposed-EMI coverage: " + emiCoverage + "x; bank-balance / loan-principal coverage: " + balanceCoverage + "x.");

        if (positiveMonths < monthCount)
            findings.add((monthCount - positiveMonths) + " month(s) had non-positive estimated savings capacity.");

        int score = ruleScore;
        String summary = "Across " + monthCount + " month(s), estimated monthly savings capacity is " +
                avgSavings + " against a proposed EMI of " + proposedEmi + ". Latest bank balance is " + lastBalance +
                ". Statement risk: " + LoanMath.band(score) + " (" + score + "/10). Rent: " + detectedMonthlyRent + ".";

        return new StatementRiskResult(score, LoanMath.band(score), avgIncome, avgOutflow, avgInvestments, avgSavings, proposedEmi,
                emiCoverage, lastBalance, balanceCoverage, monthCount, positiveMonths, findings, summary, detectedMonthlyRent); // pass rent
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
