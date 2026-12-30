package com.mrrisk.records.statementAnalysis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InvestmentAnalysis(

        BigDecimal totalContributions,
        BigDecimal totalRedemptions,
        BigDecimal estimatedRedemptionsConsumed,
        BigDecimal estimatedUnconsumedRedemptions,
        BigDecimal netInvestment,
        BigDecimal averageMonthlyInvestment

) {
}
