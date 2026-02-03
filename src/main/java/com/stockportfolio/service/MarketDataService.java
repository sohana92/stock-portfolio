package com.stockportfolio.service;

import org.springframework.stereotype.Service;
import yahoofinance.YahooFinance;
@Service
public class MarketDataService {

        public Double getLivePrice(String symbol) {
            try {
                yahoofinance.Stock stock = YahooFinance.get(symbol);
                return stock.getQuote().getPrice().doubleValue();
            } catch (Exception e) {
                throw new RuntimeException("Failed to fetch live price");
            }
        }
    }


