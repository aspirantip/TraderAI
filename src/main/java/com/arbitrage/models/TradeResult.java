package com.arbitrage.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TradeResult {
    private String id;
    private String arbitrageOpportunityId;
    private String baseCurrency;
    private String quoteCurrency;
    private String intermediateCurrency;
    private BigDecimal buyAmount;
    private BigDecimal sellAmount;
    private BigDecimal actualProfit;
    private BigDecimal fees;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String buyExchange;
    private String sellExchange;
    private String crossExchange;
    private String status;
    private String errorMessage;

    public TradeResult() {}

    public TradeResult(String id, String arbitrageOpportunityId, String baseCurrency, 
                      String quoteCurrency, String intermediateCurrency, BigDecimal buyAmount, 
                      BigDecimal sellAmount, BigDecimal actualProfit, BigDecimal fees, 
                      LocalDateTime startTime, LocalDateTime endTime, String buyExchange, 
                      String sellExchange, String crossExchange, String status, String errorMessage) {
        this.id = id;
        this.arbitrageOpportunityId = arbitrageOpportunityId;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.intermediateCurrency = intermediateCurrency;
        this.buyAmount = buyAmount;
        this.sellAmount = sellAmount;
        this.actualProfit = actualProfit;
        this.fees = fees;
        this.startTime = startTime;
        this.endTime = endTime;
        this.buyExchange = buyExchange;
        this.sellExchange = sellExchange;
        this.crossExchange = crossExchange;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getArbitrageOpportunityId() {
        return arbitrageOpportunityId;
    }

    public void setArbitrageOpportunityId(String arbitrageOpportunityId) {
        this.arbitrageOpportunityId = arbitrageOpportunityId;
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

    public BigDecimal getBuyAmount() {
        return buyAmount;
    }

    public void setBuyAmount(BigDecimal buyAmount) {
        this.buyAmount = buyAmount;
    }

    public BigDecimal getSellAmount() {
        return sellAmount;
    }

    public void setSellAmount(BigDecimal sellAmount) {
        this.sellAmount = sellAmount;
    }

    public BigDecimal getActualProfit() {
        return actualProfit;
    }

    public void setActualProfit(BigDecimal actualProfit) {
        this.actualProfit = actualProfit;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public void setFees(BigDecimal fees) {
        this.fees = fees;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "TradeResult{" +
                "id='" + id + '\'' +
                ", arbitrageOpportunityId='" + arbitrageOpportunityId + '\'' +
                ", baseCurrency='" + baseCurrency + '\'' +
                ", quoteCurrency='" + quoteCurrency + '\'' +
                ", intermediateCurrency='" + intermediateCurrency + '\'' +
                ", buyAmount=" + buyAmount +
                ", sellAmount=" + sellAmount +
                ", actualProfit=" + actualProfit +
                ", fees=" + fees +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", buyExchange='" + buyExchange + '\'' +
                ", sellExchange='" + sellExchange + '\'' +
                ", crossExchange='" + crossExchange + '\'' +
                ", status='" + status + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}
