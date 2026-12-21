package com.mrrisk.model;

import java.math.BigDecimal;
import java.util.List;

public record StatementRiskResult(
        int riskScore,
        String riskBand,
        BigDecimal averageMonthlyIncome,
        BigDecimal averageMonthlyNonInvestmentOutflow,
        BigDecimal averageMonthlyInvestments,
        BigDecimal averageMonthlySavingsCapacity,
        BigDecimal proposedEmi,
        BigDecimal emiCoverageRatio,
        BigDecimal latestClosingBalance,
        BigDecimal bankBalanceToLoanRatio,
        int monthsAnalysed,
        int positiveSavingsMonths,
        List<String> keyFindings,
        String briefSummary,
        BigDecimal detectedMonthlyRent) {
}
