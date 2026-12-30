package com.mrrisk.records.reports;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FinancialSummary(

        BigDecimal totalRegularIncome,

        BigDecimal totalAdditionalIncome,

        BigDecimal totalGenuineExpenses,

        BigDecimal averageMonthlyIncome,

        BigDecimal averageMonthlyExpenses,

        BigDecimal averageMonthlySavings,

        BigDecimal averageMonthlyRent,

        BigDecimal averageMonthlyInvestments,

        BigDecimal highestMonthlyExpense,

        String highestExpenseMonth,

        BigDecimal openingBalance,

        BigDecimal closingBalance

) {
}
