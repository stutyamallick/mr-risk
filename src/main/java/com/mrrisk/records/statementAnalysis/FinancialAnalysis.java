package com.mrrisk.records.statementAnalysis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mrrisk.records.reports.FinancialSummary;
import com.mrrisk.records.reports.Reconciliation;
import com.mrrisk.records.reports.SalaryProfile;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FinancialAnalysis(

        String accountHolder,

        String currency,

        String statementStartDate,

        String statementEndDate,

        Integer statementMonths,

        SalaryProfile salaryProfile,

        FinancialSummary summary,

        List<MonthlyAnalysis> monthlyBreakdown,

        ExpenseAverages expenseAverages,

        InvestmentAnalysis investmentAnalysis,

        CreditCardAnalysis creditCardAnalysis,

        Reconciliation reconciliation,

        List<String> dataQualityWarnings

) {
}
