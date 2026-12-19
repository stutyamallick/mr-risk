package com.mrrisk.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record EquityHoldingRisk(
        String symbol, String companyName, BigDecimal quantity, BigDecimal currentPrice, BigDecimal currentValue,
        String currentRating, String strength, String marketCapCategory,
        BigDecimal expectedThreeMonthUpsidePercent, BigDecimal expectedThreeMonthDownsidePercent,
        BigDecimal expectedMinimumPrice, BigDecimal expectedMaximumPrice,
        BigDecimal expectedMinimumHoldingValue, BigDecimal expectedMaximumHoldingValue,
        String currency, LocalDateTime dataAsOf, int aiRiskScore, List<String> riskFlags) { }
