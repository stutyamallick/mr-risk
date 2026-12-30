package com.mrrisk.service;

import com.mrrisk.records.documents.DocumentExtraction;
import com.mrrisk.records.documents.DocumentType;
import com.mrrisk.records.reports.*;
import com.mrrisk.records.statementAnalysis.FinancialAnalysis;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.mrrisk.records.PromptsConstants.FINANCIAL_DOCUMENT_ANALYSIS_INSTRUCTIONS;

@Service
public class FinancialDocumentAnalysisService {

    private final ChatClient chatClient;
    private final BankStatementAnalysisService bankStatementAnalysisService;

    public FinancialDocumentAnalysisService(
            ChatClient.Builder builder,
            BankStatementAnalysisService bankStatementAnalysisService) {
        this.chatClient = builder.build();
        this.bankStatementAnalysisService = bankStatementAnalysisService;
    }

    public FinancialAnalysisReport analyzeDocuments(
            List<MultipartFile> files) throws IOException {

        List<DocumentExtraction> extractions = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (int i = 0; i < files.size(); i++) {

            MultipartFile file = files.get(i);

            String text = extractPdfText(file.getBytes());

            DocumentExtraction e = extractFinancialInformation(text, i + 1);
            DocumentExtraction updatedExtraction = new DocumentExtraction(
                    e.documentType(), e.provider(), e.accountIdentifier(), e.statementDate(), e.reportingPeriod(),
                    e.currency(), e.totalCurrentValue(), e.investedAmount(), e.realizedProfitLoss(),
                    e.unrealizedProfitLoss(), e.sumAssured(), e.surrenderValue(), e.maturityValue(),
                    e.extractionConfidence(), e.warnings(), file.getBytes()
            );

            extractions.add(updatedExtraction);
        }

        List<DocumentExtraction> bankStatements = extractions.stream()
                .filter(d -> d.documentType() == DocumentType.BANK_STATEMENT)
                .toList();

        List<FinancialAnalysis> bankAnalyses = new ArrayList<>();

        for (DocumentExtraction extraction : bankStatements)
            bankAnalyses.add(bankStatementAnalysisService.analyzeBankStatement(extraction.originalPdfBytes()));

        AssetSummary assets = calculateAssets(extractions);

        ProfitLossSummary profitLoss = calculateEquityProfitLoss(extractions);

        InsuranceSummary insurance = calculateInsurance(extractions);

        List<DocumentSummary> documentSummaries = extractions.stream()
                .map(d -> new DocumentSummary(
                        d.documentType(),
                        d.provider(),
                        d.accountIdentifier(),
                        d.statementDate(),
                        d.extractionConfidence(),
                        d.warnings()
                ))
                .toList();

        warnings.addAll(
                extractions.stream()
                        .flatMap(d -> d.warnings().stream())
                        .toList()
        );

        return new FinancialAnalysisReport(
                bankAnalyses,
                assets,
                insurance,
                profitLoss,
                documentSummaries,
                warnings
        );
    }

    private DocumentExtraction extractFinancialInformation(
            String documentText,
            int documentNumber) {

        String prompt = """
                Analyse the following financial document.

                DOCUMENT CONTENT:
                %s

                Identify the document type from its actual content.
                Do not use the filename or assume the document type.

                Return a structured DocumentExtraction object.
                """.formatted(documentText);

        return chatClient.prompt()
                .system(FINANCIAL_DOCUMENT_ANALYSIS_INSTRUCTIONS)
                .user(prompt)
                .call()
                .entity(DocumentExtraction.class);
    }

    private String extractPdfText(byte[] pdfBytes) throws IOException {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException("Empty PDF.");
        }

        try (var document = Loader.loadPDF(pdfBytes)) {

            if (document.isEncrypted()) {
                throw new IllegalArgumentException(
                        "Encrypted PDFs are not supported.");
            }

            return new PDFTextStripper().getText(document);
        }
    }

    private AssetSummary calculateAssets(
            List<DocumentExtraction> documents) {

        BigDecimal providentFund = sumValues(
                documents, DocumentType.PROVIDENT_FUND);

        BigDecimal mutualFunds = sumValues(
                documents, DocumentType.MUTUAL_FUND);

        BigDecimal equity = sumValues(
                documents, DocumentType.EQUITY_HOLDINGS);

        BigDecimal bankBalance = BigDecimal.ZERO;

        BigDecimal totalFinancialAssets =
                providentFund.add(mutualFunds).add(equity).add(bankBalance);

        return new AssetSummary(
                providentFund,
                mutualFunds,
                equity,
                bankBalance,
                totalFinancialAssets,
                "Excludes liabilities and insurance sum assured. "
                        + "Duplicate or overlapping account statements must "
                        + "be reconciled before treating this as net worth."
        );
    }

    private BigDecimal sumValues(
            List<DocumentExtraction> documents,
            DocumentType type) {

        Map<String, DocumentExtraction> latestByAccount =
                documents.stream()
                        .filter(d -> d.documentType() == type)
                        .collect(Collectors.toMap(
                                this::accountKey,
                                d -> d,
                                (a, b) -> compareDates(a, b) >= 0 ? a : b
                        ));

        return latestByAccount.values().stream()
                .map(d -> zero(d.totalCurrentValue()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String accountKey(DocumentExtraction d) {
        String provider = Optional.ofNullable(d.provider())
                .orElse("UNKNOWN").trim().toUpperCase();

        String account = Optional.ofNullable(d.accountIdentifier())
                .orElse("UNKNOWN").trim().toUpperCase();

        return provider + "|" + account;
    }

    private int compareDates(
            DocumentExtraction a,
            DocumentExtraction b) {

        if (a.statementDate() == null) return -1;
        if (b.statementDate() == null) return 1;

        return a.statementDate().compareTo(b.statementDate());
    }

    private ProfitLossSummary calculateEquityProfitLoss(
            List<DocumentExtraction> documents) {

        List<DocumentExtraction> pnlDocuments = documents.stream()
                .filter(d -> d.documentType() == DocumentType.EQUITY_PNL)
                .toList();

        BigDecimal realizedProfitLoss = pnlDocuments.stream()
                .map(d -> zero(d.realizedProfitLoss()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal unrealizedProfitLoss = pnlDocuments.stream()
                .map(d -> zero(d.unrealizedProfitLoss()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProfitLoss =
                realizedProfitLoss.add(unrealizedProfitLoss);

        return new ProfitLossSummary(
                realizedProfitLoss,
                unrealizedProfitLoss,
                totalProfitLoss,
                pnlDocuments.size(),
                pnlDocuments.stream()
                        .map(DocumentExtraction::reportingPeriod)
                        .filter(Objects::nonNull)
                        .toList()
        );
    }

    private InsuranceSummary calculateInsurance(
            List<DocumentExtraction> documents) {

        List<DocumentExtraction> policies = documents.stream()
                .filter(d -> d.documentType() == DocumentType.LIFE_INSURANCE)
                .toList();

        BigDecimal totalSumAssured = policies.stream()
                .map(d -> zero(d.sumAssured()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSurrenderValue = policies.stream()
                .map(d -> zero(d.surrenderValue()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalMaturityValue = policies.stream()
                .map(d -> zero(d.maturityValue()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InsuranceSummary(
                policies.size(),
                totalSumAssured,
                totalSurrenderValue,
                totalMaturityValue
        );
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

}
