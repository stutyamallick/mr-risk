package com.mrrisk.records.reports;

import com.mrrisk.records.documents.DocumentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DocumentSummary(
        DocumentType documentType,
        String provider,
        String accountIdentifier,
        LocalDate statementDate,
        BigDecimal extractionConfidence,
        List<String> warnings
) {
}
