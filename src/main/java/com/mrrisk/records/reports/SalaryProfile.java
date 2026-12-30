package com.mrrisk.records.reports;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalaryProfile(

        String previousEmployer,
        String currentEmployer,
        BigDecimal previousMonthlySalary,
        BigDecimal currentMonthlySalary,
        BigDecimal salaryChangePercentage,
        BigDecimal normalizedAdditionalIncome,
        BigDecimal normalizedMonthlyIncome,
        Boolean latestSalaryProvisional

) {
}
