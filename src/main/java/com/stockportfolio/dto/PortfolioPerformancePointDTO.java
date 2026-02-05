package com.stockportfolio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PortfolioPerformancePointDTO {

    private LocalDate date;
    private BigDecimal investedAmount;
    private BigDecimal currentValue;

    public PortfolioPerformancePointDTO() {
    }

    public PortfolioPerformancePointDTO(LocalDate date, BigDecimal investedAmount, BigDecimal currentValue) {
        this.date = date;
        this.investedAmount = investedAmount;
        this.currentValue = currentValue;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getInvestedAmount() {
        return investedAmount;
    }

    public void setInvestedAmount(BigDecimal investedAmount) {
        this.investedAmount = investedAmount;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }
}

