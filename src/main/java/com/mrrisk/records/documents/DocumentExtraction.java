package com.mrrisk.records.documents;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentExtraction(
        DocumentType documentType,
        String provider,
        String accountIdentifier,
        LocalDate statementDate,
        String reportingPeriod,
        String currency,
        BigDecimal totalCurrentValue,
        BigDecimal investedAmount,
        BigDecimal realizedProfitLoss,
        BigDecimal unrealizedProfitLoss,
        BigDecimal sumAssured,
        BigDecimal surrenderValue,
        BigDecimal maturityValue,
        BigDecimal extractionConfidence,
        List<String> warnings,
        byte[] originalPdfBytes
) {
}
