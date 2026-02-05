// File: src/main/java/com/stockportfolio/alert/Alert.java
package com.stockportfolio.model.alert;

import java.math.BigDecimal;

import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.model.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType type;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal threshold;

    @Column(nullable = false)
    private boolean triggered = false;

    public Alert() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Stock getStock() {
        return stock;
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

    public void setUser(User user) {
        this.user = user;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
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
