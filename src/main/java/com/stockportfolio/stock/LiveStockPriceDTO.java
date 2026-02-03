// File: src/main/java/com/stockportfolio/stock/LiveStockPriceDTO.java
package com.stockportfolio.stock;

import java.math.BigDecimal;

public class LiveStockPriceDTO {

    private String symbol;
    private BigDecimal currentPrice;
    private BigDecimal dayChange;
    private BigDecimal percentageChange;

    public LiveStockPriceDTO() {
    }

    public LiveStockPriceDTO(String symbol, BigDecimal currentPrice, BigDecimal dayChange, BigDecimal percentageChange) {
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.dayChange = dayChange;
        this.percentageChange = percentageChange;
    }

    // Getters and setters

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getDayChange() {
        return dayChange;
    }

    public BigDecimal getPercentageChange() {
        return percentageChange;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setDayChange(BigDecimal dayChange) {
        this.dayChange = dayChange;
    }

    public void setPercentageChange(BigDecimal percentageChange) {
        this.percentageChange = percentageChange;
    }
}