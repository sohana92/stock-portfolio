// File: src/main/java/com/stockportfolio/holding/Holding.java
package com.stockportfolio.model.holding;

import java.math.BigDecimal;

import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.model.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "holdings")
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal avgBuyPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    public Holding() {
    }

    public Holding(Long id, BigDecimal quantity, BigDecimal avgBuyPrice, User user, Stock stock) {
        this.id = id;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
        this.user = user;
        this.stock = stock;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getAvgBuyPrice() {
        return avgBuyPrice;
    }

    public User getUser() {
        return user;
    }

    public Stock getStock() {
        return stock;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public void setAvgBuyPrice(BigDecimal avgBuyPrice) {
        this.avgBuyPrice = avgBuyPrice;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }
}