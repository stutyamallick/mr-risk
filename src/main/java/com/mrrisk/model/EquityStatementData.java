package com.mrrisk.model;

import java.util.List;

public record EquityStatementData(String investorName, String currency, List<StockHolding> holdings) {
}
