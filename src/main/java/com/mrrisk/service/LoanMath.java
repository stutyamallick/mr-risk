package com.mrrisk.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class LoanMath {
    private LoanMath() {}
    public static BigDecimal emi(BigDecimal principal, BigDecimal annualRatePercent, int months) {
        double p = principal.doubleValue();
        double r = annualRatePercent.doubleValue() / 1200.0;

        if (months <= 0)
            throw new IllegalArgumentException("Tenure must be positive");

        double result = r == 0 ? p / months : p * r * Math.pow(1 + r, months) / (Math.pow(1 + r, months) - 1);

        return BigDecimal.valueOf(result).setScale(2, RoundingMode.HALF_UP);
    }
    public static int clampScore(double score) {
        return (int) Math.max(1, Math.min(10, Math.round(score)));
    }

    public static int blendWithAi(int evidenceScore, int aiScore, double aiWeight) {
        int blended = clampScore(evidenceScore * (1.0 - aiWeight) + aiScore * aiWeight);
        return Math.max(1, Math.min(10, Math.max(evidenceScore - 2, Math.min(evidenceScore + 2, blended))));
    }
    public static String band(int score) {
        if (score <= 2) return "LOW";
        if (score <= 4) return "MODERATE";
        if (score <= 6) return "ELEVATED";
        if (score <= 8) return "HIGH";
        return "VERY_HIGH";
    }
}
