package com.mrrisk.records.statementAnalysis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MonthlyAnalysis(

        String month,

        BigDecimal regularSalary,

        BigDecimal additionalIncome,

        BigDecimal totalIncome,

        BigDecimal totalExpenses,

        BigDecimal rent,

        BigDecimal creditCardBill,

        BigDecimal investmentContribution,

        BigDecimal investmentRedemption,

        BigDecimal estimatedRedemptionConsumed,

        BigDecimal netInvestment,

        BigDecimal otherExpenses,

        BigDecimal closingBalance,

        Map<String, BigDecimal> categoryExpenses,

        List<String> exceptionalExpenseDescriptions,

        String observations

) {
}
