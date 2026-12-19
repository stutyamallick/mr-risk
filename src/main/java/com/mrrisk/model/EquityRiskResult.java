package com.mrrisk.model;

import java.math.BigDecimal;
import java.util.List;

public record EquityRiskResult(
        int riskScore,
        String riskBand,
        BigDecimal currentPortfolioValue,
        BigDecimal estimatedMinimumPortfolioValue,
        BigDecimal loanAmount,
        BigDecimal currentValueToLoanRatio,
        BigDecimal minimumValueToLoanRatio,
        BigDecimal weightedDownsidePercent,
        BigDecimal smallCapExposurePercent,
        BigDecimal midCapExposurePercent,
        BigDecimal largeCapExposurePercent,
        List<EquityHoldingRisk> holdings,
        List<String> keyFindings,
        String briefSummary,
        boolean marketDataComplete) {
}
