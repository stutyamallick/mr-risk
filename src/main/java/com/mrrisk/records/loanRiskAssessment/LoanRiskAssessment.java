package com.mrrisk.records.loanRiskAssessment;

import java.math.BigDecimal;
import java.util.List;

public record LoanRiskAssessment(
        Integer riskScore,
        String riskCategory,
        BigDecimal currentMonthlySalary,
        BigDecimal adjustedMonthlyExpenses,
        BigDecimal monthlySavings,
        BigDecimal postEmiSurplus,
        BigDecimal proposedEmi,
        BigDecimal savingsToEmiRatio,
        BigDecimal totalAssets,
        BigDecimal sixMonthRequirement,
        BigDecimal runwayMonths,
        BigDecimal runwayRatio,
        BigDecimal runwayShortfall,
        BigDecimal insuranceSumAssured,
        BigDecimal requiredInsuranceCover,
        BigDecimal insuranceCoverageRatio,
        BigDecimal insuranceShortfall,
        BigDecimal tradingProfitAdjustment,
        String assessment,
        List<String> riskFactors,
        List<String> positiveFactors
) {}
