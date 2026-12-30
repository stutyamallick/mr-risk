package com.mrrisk.records.statementAnalysis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExpenseAverages(

        BigDecimal monthlyAverage,

        Map<String, BigDecimal> categoryMonthlyAverages,

        BigDecimal averageRent,

        BigDecimal averageCreditCardBill,

        BigDecimal averageOccasionalExpenses,

        BigDecimal averageRecurringExpenses

) {
}
