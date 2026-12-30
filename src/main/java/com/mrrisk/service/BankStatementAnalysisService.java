package com.mrrisk.service;

import com.mrrisk.records.statementAnalysis.FinancialAnalysis;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.io.IOException;

import static com.mrrisk.records.PromptsConstants.FINANCIAL_ANALYSIS_SKILL;
import static com.mrrisk.records.PromptsConstants.OUTPUT_INSTRUCTIONS;

@Service
public class BankStatementAnalysisService {

    private final ChatClient chatClient;

    public BankStatementAnalysisService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public FinancialAnalysis analyzeBankStatement(byte[] pdfBytes) {

        String extractedText = extractPdfText(pdfBytes);

        String prompt = """
                Analyze the complete bank statement below.

                Apply all the financial analysis skills.
                Correlate transactions across all months.

                Do not classify transactions independently.
                Do not omit any statement month.

                BANK STATEMENT:
                %s

                OUTPUT REQUIREMENTS:
                %s
                """.formatted(
                extractedText,
                OUTPUT_INSTRUCTIONS
        );

        return chatClient.prompt()
                .system(FINANCIAL_ANALYSIS_SKILL)
                .user(prompt)
                .call()
                .entity(FinancialAnalysis.class);
    }

    private String extractPdfText(byte[] pdfBytes) {

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            PDFTextStripper stripper = new PDFTextStripper();

            stripper.setSortByPosition(true);

            return stripper.getText(document);

        } catch (IOException e) {
            throw new IllegalStateException("Failed to extract bank statement PDF", e);
        }
    }

}
