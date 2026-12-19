package com.mrrisk.model;

import java.math.BigDecimal;
import java.util.List;

/** Structured judgement returned by a specialist LLM review. */
public record AiRiskOpinion(
        int riskScore,
        String riskBand,
        String rationale,
        List<String> riskFactors,
        BigDecimal suggestedDownsidePercent,
        String guidance) {
}
