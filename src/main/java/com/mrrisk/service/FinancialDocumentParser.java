package com.mrrisk.service;

import tools.jackson.databind.ObjectMapper;
import com.mrrisk.model.BankStatementData;
import com.mrrisk.model.EquityStatementData;
import org.springframework.stereotype.Service;

@Service
public class FinancialDocumentParser {
    private final ObjectMapper mapper;

    public FinancialDocumentParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public BankStatementData extractBankStatement(String bankDataJson) {
        try {
            return mapper.readValue(cleanJson(bankDataJson), BankStatementData.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not normalize bank statement into transaction data: " + e.getMessage(), e);
        }
    }

    public EquityStatementData extractEquityStatement(String equityDataJson) {
        try {
            return mapper.readValue(cleanJson(equityDataJson), EquityStatementData.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not normalize equity statement into holdings: " + e.getMessage(), e);
        }
    }

    private String cleanJson(String response) {
        String cleaned = response == null ? "" : response.trim();

        if (cleaned.startsWith("```"))
            cleaned = cleaned
                    .replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "");

        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');

        if (start < 0 || end < start)
            throw new IllegalArgumentException("Model did not return a JSON object");

        return cleaned.substring(start, end + 1);
    }
}
