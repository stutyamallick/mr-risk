package com.mrrisk.model;

import java.math.BigDecimal;

public record StockHolding(
        String symbol,
        String companyName,
        BigDecimal quantity,
        BigDecimal averagePurchasePrice,
        String exchange) {
}
