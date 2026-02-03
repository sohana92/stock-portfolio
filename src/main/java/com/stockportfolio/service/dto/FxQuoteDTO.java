package com.stockportfolio.service.dto;

import java.math.BigDecimal;

public class FxQuoteDTO {
    private String symbol;
    private BigDecimal rate;

    public FxQuoteDTO() {}

    public FxQuoteDTO(String symbol, BigDecimal rate) {
        this.symbol = symbol;
        this.rate = rate;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
}
