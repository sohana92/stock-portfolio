// File: src/main/java/com/stockportfolio/watchlist/WatchlistDTO.java
package com.stockportfolio.watchlist;

import java.math.BigDecimal;

public class WatchlistDTO {

    private Long id;
    private Long userId;
    private Long stockId;
    private String stockSymbol;
    private String companyName;
    private BigDecimal currentPrice;
    private BigDecimal dayChange;
    private BigDecimal percentChange;

    public WatchlistDTO() {
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getStockId() {
        return stockId;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getDayChange() {
        return dayChange;
    }

    public BigDecimal getPercentChange() {
        return percentChange;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setStockId(Long stockId) {
        this.stockId = stockId;
    }

    public void setStockSymbol(String stockSymbol) {
        this.stockSymbol = stockSymbol;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setDayChange(BigDecimal dayChange) {
        this.dayChange = dayChange;
    }

    public void setPercentChange(BigDecimal percentChange) {
        this.percentChange = percentChange;
    }
}
