package com.mrrisk.records.reports;

import java.math.BigDecimal;

public record AssetSummary(
        BigDecimal providentFundValue,
        BigDecimal mutualFundValue,
        BigDecimal equityValue,
        BigDecimal bankBalance,
        BigDecimal totalFinancialAssets,
        String limitations
) {
}