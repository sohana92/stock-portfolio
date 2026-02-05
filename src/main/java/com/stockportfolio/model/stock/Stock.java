// File: src/main/java/com/stockportfolio/stock/Stock.java
package com.stockportfolio.model.stock;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String symbol;

    @Column(nullable = false)
    private String companyName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sector sector;

    @Column(precision = 19, scale = 4)
    private BigDecimal lastKnownPrice;

    public Stock() {
    }

    public Stock(Long id, String symbol, String companyName, Sector sector, BigDecimal lastKnownPrice) {
        this.id = id;
        this.symbol = symbol;
        this.companyName = companyName;
        this.sector = sector;
        this.lastKnownPrice = lastKnownPrice;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public Sector getSector() {
        return sector;
    }

    public BigDecimal getLastKnownPrice() {
        return lastKnownPrice;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public void setLastKnownPrice(BigDecimal lastKnownPrice) {
        this.lastKnownPrice = lastKnownPrice;
    }
}