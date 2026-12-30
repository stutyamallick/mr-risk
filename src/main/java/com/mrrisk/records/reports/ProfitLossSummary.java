package com.mrrisk.records.reports;

import java.math.BigDecimal;
import java.util.List;

public record ProfitLossSummary(
        BigDecimal realizedProfitLoss,
        BigDecimal unrealizedProfitLoss,
        BigDecimal totalProfitLoss,
        int sourceDocumentCount,
        List<String> reportingPeriods
) {
}
