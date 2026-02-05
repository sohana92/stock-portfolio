// File: src/main/java/com/stockportfolio/portfolio/DiversificationDTO.java
package com.stockportfolio.dto;

import java.math.BigDecimal;

import com.stockportfolio.model.stock.Sector;

public class DiversificationDTO {

    private Sector sector;
    private BigDecimal value;
    private BigDecimal percentage;

    public DiversificationDTO() {
    }

    public DiversificationDTO(Sector sector, BigDecimal value, BigDecimal percentage) {
        this.sector = sector;
        this.value = value;
        this.percentage = percentage;
    }

    // Getters and setters

    public Sector getSector() {
        return sector;
    }

    public BigDecimal getValue() {
        return value;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
}