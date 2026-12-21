package com.mrrisk.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LoanRequest(
        @NotNull @DecimalMin("1.00") BigDecimal loanAmount,
        @DecimalMin("0.00") BigDecimal annualInterestRate,
        @Min(1) @Max(360) Integer tenureMonths,
        BigDecimal monthlyEmi, String loanType) {
}
