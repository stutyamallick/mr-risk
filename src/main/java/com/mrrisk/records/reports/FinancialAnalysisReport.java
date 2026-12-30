package com.mrrisk.records.reports;

import com.mrrisk.records.statementAnalysis.FinancialAnalysis;

import java.util.List;

public record FinancialAnalysisReport(
        List<FinancialAnalysis> bankStatementAnalyses,
        AssetSummary assets,
        InsuranceSummary insurance,
        ProfitLossSummary equityProfitLoss,
        List<DocumentSummary> documents,
        List<String> warnings
) {
}
