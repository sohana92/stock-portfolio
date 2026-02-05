// File: src/main/java/com/stockportfolio/stock/LiveStockService.java
package com.stockportfolio.service;

import java.math.BigDecimal;
import java.util.Map;

import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.repository.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class LiveStockService {

    private static final Logger log = LoggerFactory.getLogger(LiveStockService.class);

    private final RestTemplate restTemplate;
    private final StockRepository stockRepository;

    /**
     * Finnhub base URL, e.g. https://finnhub.io/api/v1
     */
    @Value("${finnhub.api.base-url:https://finnhub.io/api/v1}")
    private String finnhubBaseUrl;

    /**
     * Finnhub API key (free tier available).
     */
    @Value("${finnhub.api.key}")
    private String finnhubApiKey;

    public LiveStockService(RestTemplate restTemplate, StockRepository stockRepository) {
        this.restTemplate = restTemplate;
        this.stockRepository = stockRepository;
    }

    /**
     * Fetches live stock price from Finnhub /quote endpoint.
     * Falls back to lastKnownPrice from DB if API fails.
     *
     * Finnhub response:
     *  c: current price
     *  d: change
     *  dp: percent change
     */
    public LiveStockPriceDTO fetchLivePrice(String symbol) {
        String url = finnhubBaseUrl + "/quote?symbol=" + symbol + "&token=" + finnhubApiKey;

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || response.isEmpty()) {
                return buildFallback(symbol);
            }

            BigDecimal price = toBigDecimal(response.get("c"));
            BigDecimal change = toBigDecimal(response.get("d"));
            BigDecimal percentChange = toBigDecimal(response.get("dp"));

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                return buildFallback(symbol);
            }

            return new LiveStockPriceDTO(symbol, price, change, percentChange);
        } catch (Exception ex) {
            log.debug("Finnhub live price fetch failed for {}: {}", symbol, ex.getMessage());
            return buildFallback(symbol);
        }
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.toString().replace(",", "").trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private LiveStockPriceDTO buildFallback(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found for symbol: " + symbol));

        BigDecimal price = stock.getLastKnownPrice() != null ? stock.getLastKnownPrice() : BigDecimal.ZERO;
        return new LiveStockPriceDTO(symbol, price, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
