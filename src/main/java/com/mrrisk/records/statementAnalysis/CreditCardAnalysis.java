package com.mrrisk.records.statementAnalysis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreditCardAnalysis(

        BigDecimal totalCreditCardPayments,
        BigDecimal averageMonthlyCreditCardBill,
        BigDecimal maximumMonthlyCreditCardBill,
        String maximumBillMonth
) {
}
