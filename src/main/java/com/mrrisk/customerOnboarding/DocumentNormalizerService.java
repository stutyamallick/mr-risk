package com.mrrisk.customerOnboarding;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class DocumentNormalizerService {

    private final ChatClient chatClient;

    public DocumentNormalizerService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String normalizeBankStatement(String pdfText) {
        return chatClient.prompt()
                .system("""
                    Extract individual bank transactions.
                    Return ONLY one transaction per line in this format:
                    yyyy-MM-dd|description|amount|DEBIT
                    yyyy-MM-dd|description|amount|CREDIT

                    Use positive absolute amounts. Preserve dates and detailed merchant/reference descriptions so transaction can eb categorized later.
                    Exclude balance/summary rows and do not invent data.
                    Determine debit or credit only when clear. Skip ambiguous rows.
                    Do not include headers, markdown, commentary or code fences.
                    """)
                .user(pdfText)
                .call()
                .content();
    }

    public String normalizeEquityHoldings(String pdfText) {
        return chatClient.prompt()
                .system("""
                    Extract individual equity holdings.
                    Return ONLY one holding per line:
                    exchangeSymbol|quantity|averagePurchasePrice

                    Use a verified symbol from the document when available.
                    Do not invent missing quantities or prices. Skip rows that
                    cannot be interpreted reliably. Do not include current price
                    unless it is part of this exact schema; it is not needed.
                    Do not include headers, markdown, commentary or code fences.
                    """)
                .user(pdfText)
                .call()
                .content();
    }
}
