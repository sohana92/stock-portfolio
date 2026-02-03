// File: src/main/java/com/stockportfolio/portfolio/PortfolioSummaryDTO.java
package com.stockportfolio.portfolio;

import java.math.BigDecimal;

public class PortfolioSummaryDTO {

    private Long userId;
    private BigDecimal investedAmount;
    private BigDecimal currentValue;
    private BigDecimal profitLoss;

    public PortfolioSummaryDTO() {
    }

    public PortfolioSummaryDTO(Long userId, BigDecimal investedAmount, BigDecimal currentValue, BigDecimal profitLoss) {
        this.userId = userId;
        this.investedAmount = investedAmount;
        this.currentValue = currentValue;
        this.profitLoss = profitLoss;
    }

    // Getters and setters

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getInvestedAmount() {
        return investedAmount;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public BigDecimal getProfitLoss() {
        return profitLoss;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setInvestedAmount(BigDecimal investedAmount) {
        this.investedAmount = investedAmount;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public void setProfitLoss(BigDecimal profitLoss) {
        this.profitLoss = profitLoss;
    }
}