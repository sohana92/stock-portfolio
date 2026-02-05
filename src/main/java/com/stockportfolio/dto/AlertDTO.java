// File: src/main/java/com/stockportfolio/alert/AlertDTO.java
package com.stockportfolio.dto;

import com.stockportfolio.model.alert.AlertType;

import java.math.BigDecimal;

public class AlertDTO {

    private Long id;
    private Long userId;
    private Long stockId;
    private String stockSymbol;
    private AlertType type;
    private BigDecimal threshold;
    private boolean triggered;

    public AlertDTO() {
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

    public AlertType getType() {
        return type;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public boolean isTriggered() {
        return triggered;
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

    public void setType(AlertType type) {
        this.type = type;
    }

    public void setThreshold(BigDecimal threshold) {
        this.threshold = threshold;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }
}
