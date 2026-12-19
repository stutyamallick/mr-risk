package com.mrrisk.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record LoanRiskResponse(
        String applicationName,
        Instant assessedAt,
        BigDecimal loanAmount,
        BigDecimal annualInterestRate,
        int tenureMonths,
        BigDecimal proposedEmi,
        int overallRiskScore,
        String overallRiskBand,
        String decisionGuidance,
        int statementRiskScore,
        int equityRiskScore,
        StatementRiskResult statementAnalysis,
        EquityRiskResult equityAnalysis,
        List<String> importantCaveats,
        String methodologyVersion) {
}
