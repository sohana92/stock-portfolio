// File: src/main/java/com/stockportfolio/transaction/TransactionDTO.java
package com.stockportfolio.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockportfolio.model.stock.StockType;
import com.stockportfolio.model.transaction.TransactionType;
import jakarta.validation.constraints.NotNull;

public class TransactionDTO {

    private Long id;

    @NotNull(message = "userId is required")
    private Long userId;

    private Long stockId;
    private String stockSymbol;

    @NotNull(message = "type is required (BUY, SELL, DIVIDEND, or DEPOSIT)")
    private TransactionType type;

    private StockType stockType;

    private BigDecimal quantity;

    @NotNull(message = "price is required")
    private BigDecimal price;
    //private BigDecimal quantity;
    //private BigDecimal price;
    private LocalDateTime date;
    private BigDecimal profitLoss;

    public TransactionDTO() {
    }

    // Getters and setters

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

    public TransactionType getType() {
        return type;
    }

    public StockType getStockType() {
        return stockType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public BigDecimal getProfitLoss() {
        return profitLoss;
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

    public void setType(TransactionType type) {
        this.type = type;
    }

    public void setStockType(StockType stockType) {
        this.stockType = stockType;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setProfitLoss(BigDecimal profitLoss) {
        this.profitLoss = profitLoss;
    }
}