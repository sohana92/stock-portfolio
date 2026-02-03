// File: src/main/java/com/stockportfolio/stock/LiveStockService.java
package com.stockportfolio.stock;

import java.math.BigDecimal;
import java.util.Map;

import com.stockportfolio.exception.ResourceNotFoundException;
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

    @Value("${stock.api.base-url}")
    private String baseUrl;

    @Value("${stock.api.key}")
    private String apiKey;

    public LiveStockService(RestTemplate restTemplate, StockRepository stockRepository) {
        this.restTemplate = restTemplate;
        this.stockRepository = stockRepository;
    }

    /**
     * Fetches live stock price from Alpha Vantage GLOBAL_QUOTE API.
     * Falls back to lastKnownPrice from DB if API fails.
     */
    public LiveStockPriceDTO fetchLivePrice(String symbol) {
        String url = baseUrl + "?function=GLOBAL_QUOTE&symbol=" + symbol + "&apikey=" + apiKey;

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("Global Quote")) {
                return buildFallback(symbol);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> quote = (Map<String, Object>) response.get("Global Quote");
            if (quote == null || quote.isEmpty()) {
                return buildFallback(symbol);
            }

            // Alpha Vantage keys: "05. price", "09. change", "10. change percent"
            BigDecimal price = toBigDecimal(quote.get("05. price"));
            BigDecimal change = toBigDecimal(quote.get("09. change"));
            String changePercentStr = quote.get("10. change percent") != null
                    ? quote.get("10. change percent").toString().replace("%", "").trim() : "0";
            BigDecimal percentChange = toBigDecimal(changePercentStr);

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                return buildFallback(symbol);
            }

            return new LiveStockPriceDTO(symbol, price, change, percentChange);
        } catch (Exception ex) {
            log.debug("Live price fetch failed for {}: {}", symbol, ex.getMessage());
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
