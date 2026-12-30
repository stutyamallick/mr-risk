package com.mrrisk.records.loanRiskAssessment;

import java.util.List;

public record RiskOpinion(
        Integer riskScore,
        String assessment,
        List<String> riskFactors,
        List<String> positiveFactors
) {}
