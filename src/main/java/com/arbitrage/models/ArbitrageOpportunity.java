package com.arbitrage.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ArbitrageOpportunity {
    private String id;
    private String baseCurrency;
    private String quoteCurrency;
    private String intermediateCurrency;
    private BigDecimal buyPrice;
    private BigDecimal sellPrice;
    private BigDecimal crossRate;
    private BigDecimal profitPercentage;
    private BigDecimal potentialProfit;
    private LocalDateTime timestamp;
    private String buyExchange;
    private String sellExchange;
    private String crossExchange;
    private BigDecimal volume;

    public ArbitrageOpportunity() {}

    public ArbitrageOpportunity(String id, String baseCurrency, String quoteCurrency, 
                               String intermediateCurrency, BigDecimal buyPrice, 
                               BigDecimal sellPrice, BigDecimal crossRate, 
                               BigDecimal profitPercentage, BigDecimal potentialProfit, 
                               LocalDateTime timestamp, String buyExchange, 
                               String sellExchange, String crossExchange, BigDecimal volume) {
        this.id = id;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.intermediateCurrency = intermediateCurrency;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.crossRate = crossRate;
        this.profitPercentage = profitPercentage;
        this.potentialProfit = potentialProfit;
        this.timestamp = timestamp;
        this.buyExchange = buyExchange;
        this.sellExchange = sellExchange;
        this.crossExchange = crossExchange;
        this.volume = volume;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public String getQuoteCurrency() {
        return quoteCurrency;
    }

    public void setQuoteCurrency(String quoteCurrency) {
        this.quoteCurrency = quoteCurrency;
    }

    public String getIntermediateCurrency() {
        return intermediateCurrency;
    }

    public void setIntermediateCurrency(String intermediateCurrency) {
        this.intermediateCurrency = intermediateCurrency;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(BigDecimal buyPrice) {
        this.buyPrice = buyPrice;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(BigDecimal sellPrice) {
        this.sellPrice = sellPrice;
    }

    public BigDecimal getCrossRate() {
        return crossRate;
    }

    public void setCrossRate(BigDecimal crossRate) {
        this.crossRate = crossRate;
    }

    public BigDecimal getProfitPercentage() {
        return profitPercentage;
    }

    public void setProfitPercentage(BigDecimal profitPercentage) {
        this.profitPercentage = profitPercentage;
    }

    public BigDecimal getPotentialProfit() {
        return potentialProfit;
    }

    public void setPotentialProfit(BigDecimal potentialProfit) {
        this.potentialProfit = potentialProfit;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getBuyExchange() {
        return buyExchange;
    }

    public void setBuyExchange(String buyExchange) {
        this.buyExchange = buyExchange;
    }

    public String getSellExchange() {
        return sellExchange;
    }

    public void setSellExchange(String sellExchange) {
        this.sellExchange = sellExchange;
    }

    public String getCrossExchange() {
        return crossExchange;
    }

    public void setCrossExchange(String crossExchange) {
        this.crossExchange = crossExchange;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }

    @Override
    public String toString() {
        return "ArbitrageOpportunity{" +
                "id='" + id + '\'' +
                ", baseCurrency='" + baseCurrency + '\'' +
                ", quoteCurrency='" + quoteCurrency + '\'' +
                ", intermediateCurrency='" + intermediateCurrency + '\'' +
                ", buyPrice=" + buyPrice +
                ", sellPrice=" + sellPrice +
                ", crossRate=" + crossRate +
                ", profitPercentage=" + profitPercentage +
                ", potentialProfit=" + potentialProfit +
                ", timestamp=" + timestamp +
                ", buyExchange='" + buyExchange + '\'' +
                ", sellExchange='" + sellExchange + '\'' +
                ", crossExchange='" + crossExchange + '\'' +
                ", volume=" + volume +
                '}';
    }
}
