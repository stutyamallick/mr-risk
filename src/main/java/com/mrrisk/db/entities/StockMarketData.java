package com.mrrisk.db.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_market_data", indexes = @Index(name = "idx_stock_market_data_symbol", columnList = "symbol", unique = true))
public class StockMarketData {
    @Id
    @Column(length = 32, nullable = false)
    private String symbol;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "current_rating", nullable = false, length = 40)
    private String currentRating;

    @Column(name = "current_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentPrice;

    @Column(name = "expected_upside_percent", nullable = false, precision = 8, scale = 4)
    private BigDecimal expectedUpsidePercent;

    @Column(name = "expected_downside_percent", nullable = false, precision = 8, scale = 4)
    private BigDecimal expectedDownsidePercent;

    @Column(nullable = false, length = 30)
    private String strength;

    @Column(name = "market_cap_category", length = 20)
    private String marketCapCategory;

    @Column(name = "market_capitalization", precision = 22, scale = 2)
    private BigDecimal marketCapitalization;

    @Column(name = "currency", nullable = false, length = 8)
    private String currency = "INR";

    @Column(name = "data_as_of", nullable = false)
    private LocalDateTime dataAsOf;

    protected StockMarketData() { }

    public StockMarketData(String symbol, String companyName, String currentRating, BigDecimal currentPrice,
                           BigDecimal expectedUpsidePercent, BigDecimal expectedDownsidePercent, String strength,
                           String marketCapCategory, BigDecimal marketCapitalization, String currency, LocalDateTime dataAsOf) {
        this.symbol = normalize(symbol); this.companyName = companyName; this.currentRating = currentRating;
        this.currentPrice = currentPrice; this.expectedUpsidePercent = expectedUpsidePercent;
        this.expectedDownsidePercent = expectedDownsidePercent; this.strength = strength;
        this.marketCapCategory = marketCapCategory; this.marketCapitalization = marketCapitalization;
        this.currency = currency == null ? "INR" : currency; this.dataAsOf = dataAsOf;
    }


    public static String normalize(String value) { return value == null ? null : value.trim().toUpperCase().replaceAll("[^A-Z0-9._-]", ""); }
    public String getSymbol(){return symbol;} public String getCompanyName(){return companyName;}
    public String getCurrentRating(){return currentRating;} public BigDecimal getCurrentPrice(){return currentPrice;}
    public BigDecimal getExpectedUpsidePercent(){return expectedUpsidePercent;} public BigDecimal getExpectedDownsidePercent(){return expectedDownsidePercent;}
    public String getStrength(){return strength;} public String getMarketCapCategory(){return marketCapCategory;}
    public BigDecimal getMarketCapitalization(){return marketCapitalization;} public String getCurrency(){return currency;}
    public LocalDateTime getDataAsOf(){return dataAsOf;}
}
