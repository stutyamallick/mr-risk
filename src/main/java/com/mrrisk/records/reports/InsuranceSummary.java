package com.mrrisk.records.reports;

import java.math.BigDecimal;

public record InsuranceSummary(
        int policyCount,
        BigDecimal totalSumAssured,
        BigDecimal totalSurrenderValue,
        BigDecimal totalMaturityValue
) {
}
