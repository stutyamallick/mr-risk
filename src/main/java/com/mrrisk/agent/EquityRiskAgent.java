package com.mrrisk.agent;

import com.mrrisk.model.*;
import com.mrrisk.repository.StockMarketDataRepository;
import com.mrrisk.service.LoanMath;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EquityRiskAgent {
    private final StockMarketDataRepository repository;
    @Value("${mrrisk.stock-data.max-age-days:30}")
    private long maxDataAgeDays;

    public EquityRiskAgent(StockMarketDataRepository repository) {
        this.repository = repository;
    }


    public EquityRiskResult assessRisk(EquityStatementData statement, BigDecimal loanAmount) {

        if (statement.holdings() == null || statement.holdings().isEmpty())
            throw new IllegalArgumentException("No equity holdings could be extracted.");

        List<EquityHoldingRisk> results = new ArrayList<>();

        BigDecimal totalCurrent = BigDecimal.ZERO, totalMinimum = BigDecimal.ZERO, totalMaximum = BigDecimal.ZERO;
        BigDecimal small = BigDecimal.ZERO, mid = BigDecimal.ZERO, large = BigDecimal.ZERO;

        double weightedDownside = 0, capRiskWeighted = 0, aiRiskWeighted = 0;
        boolean complete = true;
        List<String> findings = new ArrayList<>();

        for (StockHolding holding : statement.holdings()) {
            List<String> flags = new ArrayList<>();
            if (holding.symbol() == null || holding.quantity() == null || holding.quantity().signum() <= 0) {
                complete = false;
                flags.add("Holding has missing symbol or invalid quantity.");
                results.add(unavailable(holding, flags));
                continue;
            }
            try {
                String key = StockMarketData.normalize(holding.symbol());
                StockMarketData db = repository.findById(key).orElseThrow(() -> new IllegalArgumentException(
                        "No stock reference data found for symbol " + key));

                if (db.getDataAsOf() == null || ChronoUnit.DAYS.between(db.getDataAsOf(), LocalDateTime.now()) > maxDataAgeDays)
                    flags.add("WARNING: H2 stock data is older than " + maxDataAgeDays + " days; refresh the stock master before relying on this valuation.");

                BigDecimal currentPrice = db.getCurrentPrice();
                BigDecimal currentValue = currentPrice.multiply(holding.quantity()).setScale(2, RoundingMode.HALF_UP);

                double downside = db.getExpectedDownsidePercent().doubleValue();
                double upside = db.getExpectedUpsidePercent().doubleValue();

                BigDecimal minPrice = currentPrice.multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(downside).movePointLeft(2)))
                        .setScale(4, RoundingMode.HALF_UP);
                BigDecimal maxPrice = currentPrice.multiply(BigDecimal.ONE.add(BigDecimal.valueOf(upside).movePointLeft(2)))
                        .setScale(4, RoundingMode.HALF_UP);
                BigDecimal minHolding = minPrice.multiply(holding.quantity())
                        .setScale(2, RoundingMode.HALF_UP);
                BigDecimal maxHolding = maxPrice.multiply(holding.quantity())
                        .setScale(2, RoundingMode.HALF_UP);

                String capCategory = normalizeCap(db.getMarketCapCategory());

                int aiScore = baseRiskScore(capCategory, db.getCurrentRating(), db.getStrength(), downside);

                results.add(new EquityHoldingRisk(db.getSymbol(), db.getCompanyName(), holding.quantity(), currentPrice, currentValue,
                        db.getCurrentRating(), db.getStrength(), capCategory, BigDecimal.valueOf(upside).setScale(2, RoundingMode.HALF_UP),
                        BigDecimal.valueOf(downside).setScale(2, RoundingMode.HALF_UP), minPrice, maxPrice, minHolding, maxHolding,
                        db.getCurrency(), db.getDataAsOf(), aiScore, flags));

                totalCurrent = totalCurrent.add(currentValue);
                totalMinimum = totalMinimum.add(minHolding);
                totalMaximum = totalMaximum.add(maxHolding);

                if ("SMALL_CAP".equals(capCategory))
                    small = small.add(currentValue);
                else if ("MID_CAP".equals(capCategory))
                    mid = mid.add(currentValue);
                else if ("LARGE_CAP".equals(capCategory))
                    large = large.add(currentValue);

                weightedDownside += currentValue.doubleValue() * downside;
                capRiskWeighted += currentValue.doubleValue() * capRisk(capCategory);
                aiRiskWeighted += currentValue.doubleValue() * aiScore;
            } catch (Exception ex) {
                complete = false;
                flags.add("H2 stock data missing or invalid for " + holding.symbol() + ": " + ex.getMessage());
                results.add(unavailable(holding, flags));
            }
        }

        if (!complete || totalCurrent.signum() == 0) {
            findings.add("H2 stock master data was missing or invalid for one or more holdings. Portfolio valuation is incomplete.");
            findings.add("Load every holding symbol into stock_market_data and rerun the assessment.");

            return new EquityRiskResult(
                    9, "VERY_HIGH", totalCurrent, totalMinimum, loanAmount,
                    ratio(totalCurrent, loanAmount), ratio(totalMinimum, loanAmount),
                    null, null, null, null,
                    results, findings,
                    "Equity risk is provisionally VERY HIGH because one or more holdings could not be valued from H2.", false);
        }

        BigDecimal currentCoverage = ratio(totalCurrent, loanAmount), minimumCoverage = ratio(totalMinimum, loanAmount);

        double coverageRisk = coverageRisk(minimumCoverage.doubleValue());
        double capRisk = capRiskWeighted / Math.max(1, totalCurrent.doubleValue());

        int ruleScore = LoanMath.clampScore(0.72 * coverageRisk + 0.28 * capRisk);
        int aiScore = LoanMath.clampScore(aiRiskWeighted / Math.max(1, totalCurrent.doubleValue()));
        int score = LoanMath.blendWithAi(ruleScore, aiScore, 0.45);
        double avgDownside = weightedDownside / Math.max(1, totalCurrent.doubleValue());

        findings.add("Current portfolio value: INR " + money(totalCurrent) + ".");
        findings.add("Database downside scenario minimum value over three months: INR "
                + money(totalMinimum) + "; upside scenario value: INR " + money(totalMaximum) + ".");

        if (results.stream().flatMap(h -> h.riskFlags().stream()).anyMatch(f -> f.startsWith("WARNING: H2 stock data is older")))
            findings.add("At least one stock record is stale. Refresh the product stock master; the system still reports the stored values but highlights their age.");


        findings.add("Minimum portfolio value / loan principal coverage: " + minimumCoverage + "x; current coverage: " + currentCoverage + "x.");
        findings.add("Value-weighted expected downside: " + round(avgDownside) + "%. This is a database-provided scenario, not a guaranteed floor.");
        findings.add("Market-cap mix by current value: large " + pct(large, totalCurrent) + "%, mid " + pct(mid, totalCurrent) + "%, small " + pct(small, totalCurrent) + "%.");
        findings.add("Equity score blends minimum-value coverage and market-cap/strength rules with value-weighted AI holding assessments.");

        String summary = "H2 values the portfolio at INR " + money(totalCurrent)
                + " currently. Its database downside scenario gives a three-month minimum estimate of INR "
                + money(totalMinimum) + " and upside scenario estimate of INR "
                + money(totalMaximum) + ". Minimum coverage of loan principal is "
                + minimumCoverage + "x. Equity risk: " + LoanMath.band(score) + " (" + score + "/10).";

        return new EquityRiskResult(score, LoanMath.band(score), totalCurrent, totalMinimum, loanAmount, currentCoverage, minimumCoverage,
                BigDecimal.valueOf(avgDownside).setScale(2, RoundingMode.HALF_UP), pct(small, totalCurrent), pct(mid, totalCurrent), pct(large, totalCurrent),
                results, findings, summary, true);
    }

    private EquityHoldingRisk unavailable(StockHolding h, List<String> flags) {
        return new EquityHoldingRisk(h.symbol(), h.companyName(), h.quantity(), null, null, null, null, "UNKNOWN", null, null, null, null, null, null, "INR", null, 10, flags);
    }

    private String normalizeCap(String value) {
        if (value == null)
            return "UNKNOWN";

        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "LARGE", "LARGE_CAP" -> "LARGE_CAP";
            case "MID", "MID_CAP" -> "MID_CAP";
            case "SMALL", "SMALL_CAP" -> "SMALL_CAP";
            default -> "UNKNOWN";
        };
    }

    private int baseRiskScore(String cap, String rating, String strength, double downside) {
        int score = switch (cap) {
            case "LARGE_CAP" -> 2;
            case "MID_CAP" -> 4;
            case "SMALL_CAP" -> 7;
            default -> 8;
        };
        String r = rating == null ? "" : rating.toUpperCase(Locale.ROOT);
        if (r.contains("SELL") || r.contains("UNDERPERFORM")) score += 2;
        else if (r.contains("HOLD") || r.contains("NEUTRAL")) score += 1;
        else if (r.contains("BUY") || r.contains("OUTPERFORM")) score -= 1;

        String s = strength == null ? "" : strength.toUpperCase(Locale.ROOT);

        if (s.contains("WEAK") || s.contains("LOW")) score += 2;
        else if (s.contains("STRONG") || s.contains("HIGH")) score -= 1;
        else {
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("([0-9]+(?:\\.[0-9]+)?)").matcher(s);
            if (matcher.find()) {
                double strengthValue = Double.parseDouble(matcher.group(1));
                if (strengthValue > 10) strengthValue /= 10.0;
                if (strengthValue <= 3) score += 2;
                else if (strengthValue <= 5) score += 1;
                else if (strengthValue >= 8) score -= 1;
            }
        }

        if (downside >= 40) score += 2;
        else if (downside >= 25) score += 1;

        return Math.max(1, Math.min(10, score));
    }

    private double capRisk(String c) {
        return switch (c) {
            case "LARGE_CAP" -> 2;
            case "MID_CAP" -> 5;
            case "SMALL_CAP" -> 8;
            default -> 9;
        };
    }

    private static BigDecimal ratio(BigDecimal n, BigDecimal d) {
        return d == null || d.signum() == 0 ? BigDecimal.ZERO : n.divide(d, 4, RoundingMode.HALF_UP);
    }

    private static BigDecimal pct(BigDecimal p, BigDecimal t) {
        return t.signum() == 0 ? BigDecimal.ZERO : p.multiply(BigDecimal.valueOf(100)).divide(t, 2, RoundingMode.HALF_UP);
    }

    private static double coverageRisk(double r) {
        if (r >= 3) return 1;
        if (r >= 2) return 2;
        if (r >= 1.5) return 3;
        if (r >= 1) return 4;
        if (r >= .75) return 5;
        if (r >= .5) return 7;
        if (r >= .25) return 8;
        return 10;
    }

    private static String money(BigDecimal n) {
        return n.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static BigDecimal round(double n) {
        return BigDecimal.valueOf(n).setScale(2, RoundingMode.HALF_UP);
    }
}
