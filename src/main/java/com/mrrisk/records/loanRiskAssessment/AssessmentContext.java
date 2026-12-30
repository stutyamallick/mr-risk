package com.mrrisk.records.loanRiskAssessment;

import java.math.BigDecimal;
import java.util.List;

public record AssessmentContext(
        String loanType,
        BigDecimal loanAmount,
        BigDecimal proposedEmi,
        Integer tenureMonths,

        BigDecimal currentMonthlySalary,
        BigDecimal adjustedMonthlyExpenses,
        BigDecimal monthlySavings,
        BigDecimal postEmiSurplus,
        BigDecimal savingsToEmiRatio,

        BigDecimal redemptionConsumed,
        BigDecimal realizedTradingProfit,
        BigDecimal tradingProfitAdjustment,

        BigDecimal providentFundValue,
        BigDecimal mutualFundValue,
        BigDecimal equityValue,
        BigDecimal bankBalance,
        BigDecimal insuranceSurrenderValue,
        BigDecimal totalAssets,
        BigDecimal assetToLoanRatio,

        BigDecimal sixMonthRequirement,
        BigDecimal runwayMonths,
        BigDecimal runwayRatio,
        BigDecimal runwayShortfall,

        BigDecimal insuranceSumAssured,
        BigDecimal requiredInsuranceCover,
        BigDecimal insuranceCoverageRatio,
        BigDecimal insuranceShortfall,

        boolean homeLoan,
        boolean latestSalaryProvisional,
        List<String> dataQualityWarnings
) {}
