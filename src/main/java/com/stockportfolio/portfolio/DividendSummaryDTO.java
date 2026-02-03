// File: src/main/java/com/stockportfolio/portfolio/DividendSummaryDTO.java
package com.stockportfolio.portfolio;

import java.math.BigDecimal;

public class DividendSummaryDTO {

    private int year;
    private BigDecimal amount;
    private BigDecimal cumulativeAmount;

    public DividendSummaryDTO() {
    }

    public DividendSummaryDTO(int year, BigDecimal amount, BigDecimal cumulativeAmount) {
        this.year = year;
        this.amount = amount;
        this.cumulativeAmount = cumulativeAmount;
    }

    // Getters and setters

    public int getYear() {
        return year;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getCumulativeAmount() {
        return cumulativeAmount;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCumulativeAmount(BigDecimal cumulativeAmount) {
        this.cumulativeAmount = cumulativeAmount;
    }
}