package com.mrrisk.records.reports;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Reconciliation(

        BigDecimal statementTotalDebits,
        BigDecimal classifiedTotalDebits,
        BigDecimal statementTotalCredits,
        BigDecimal classifiedTotalCredits,
        BigDecimal debitDifference,
        BigDecimal creditDifference,
        String explanation
) {
}
