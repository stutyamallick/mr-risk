package com.mrrisk.records.loanRiskAssessment;

import java.math.BigDecimal;

public record LoanApplication(
        BigDecimal loanAmount,
        String loanType,
        BigDecimal proposedEmi,
        Integer tenureMonths
) {}
