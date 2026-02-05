package com.stockportfolio.service;

import com.stockportfolio.dto.HistoricalQuoteDTO;
import com.stockportfolio.dto.NewsItemDTO;
import com.stockportfolio.dto.StockQuoteDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import yahoofinance.Stock;
import yahoofinance.YahooFinance;
import yahoofinance.histquotes.Interval;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class YahooFinanceDataService {

    private static final Logger log = LoggerFactory.getLogger(YahooFinanceDataService.class);

    private final RestTemplate restTemplate;

    @Value("${finnhub.api.base-url:https://finnhub.io/api/v1}")
    private String finnhubBaseUrl;

    @Value("${finnhub.api.key}")
    private String finnhubApiKey;

    // Trending/popular stock symbols for display
    private static final String[] TRENDING_SYMBOLS = {
            "AAPL", "MSFT", "GOOGL", "AMZN", "NVDA", "META", "TSLA", "BRK-B",
            "JPM", "V", "JNJ", "WMT", "PG", "UNH", "MA", "HD", "DIS", "BAC"
    };

    // Popular mutual fund symbols
    private static final String[] MUTUAL_FUND_SYMBOLS = {
            "VFIAX", "VTSAX", "VTIAX", "VBTLX", "Vanguard 500", "Vanguard Total Stock"
    };

    // Crypto symbols (Yahoo Finance format)
    private static final String[] CRYPTO_SYMBOLS = {
            "BTC-USD", "ETH-USD", "BNB-USD", "XRP-USD", "SOL-USD", "DOGE-USD", "ADA-USD"
    };

    public YahooFinanceDataService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public StockQuoteDTO getStockQuote(String symbol) {
        try {
            Stock stock = YahooFinance.get(symbol);
            if (stock == null || stock.getQuote() == null) return getDemoQuote(symbol);
            return mapToQuoteDTO(stock);
        } catch (Exception e) {
            log.warn("Failed to fetch quote for {}: {}", symbol, e.getMessage());
            return getDemoQuote(symbol);
        }
    }

    private StockQuoteDTO getDemoQuote(String symbol) {
        return getDemoTrendingStocks().stream()
            .filter(s -> s.getSymbol().equalsIgnoreCase(symbol))
            .findFirst()
            .orElse(new StockQuoteDTO(symbol, symbol, new BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal.ZERO, "USD", "Demo"));
    }

    public List<StockQuoteDTO> getMultipleStockQuotes(String[] symbols) {
        try {
            Map<String, Stock> stocks = YahooFinance.get(symbols);
            if (stocks == null) return Collections.emptyList();
            return stocks.entrySet().stream()
                    .filter(e -> e.getValue() != null && e.getValue().getQuote() != null)
                    .map(e -> mapToQuoteDTO(e.getValue()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Failed to fetch multiple quotes: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<StockQuoteDTO> getTrendingStocks() {
        List<StockQuoteDTO> data = getMultipleStockQuotes(TRENDING_SYMBOLS);
        return data.isEmpty() ? getDemoTrendingStocks() : data;
    }

    public List<StockQuoteDTO> getCryptoQuotes() {
        List<StockQuoteDTO> data = getMultipleStockQuotes(CRYPTO_SYMBOLS);
        return data.isEmpty() ? getDemoCrypto() : data;
    }

    public List<StockQuoteDTO> getMutualFundQuotes() {
        List<StockQuoteDTO> data = getMultipleStockQuotes(new String[]{"VFIAX", "VTSAX", "VTIAX", "VBTLX"});
        return data.isEmpty() ? getDemoTrendingStocks().subList(0, 4) : data;
    }

    private List<StockQuoteDTO> getDemoTrendingStocks() {
        return List.of(
            new StockQuoteDTO("AAPL", "Apple Inc", new BigDecimal("189.84"), new BigDecimal("2.15"), new BigDecimal("1.15"), "USD", "Nasdaq"),
            new StockQuoteDTO("MSFT", "Microsoft", new BigDecimal("378.91"), new BigDecimal("-1.23"), new BigDecimal("-0.32"), "USD", "Nasdaq"),
            new StockQuoteDTO("GOOGL", "Alphabet", new BigDecimal("141.80"), new BigDecimal("3.45"), new BigDecimal("2.49"), "USD", "Nasdaq"),
            new StockQuoteDTO("AMZN", "Amazon", new BigDecimal("178.25"), new BigDecimal("1.89"), new BigDecimal("1.07"), "USD", "Nasdaq"),
            new StockQuoteDTO("NVDA", "NVIDIA", new BigDecimal("495.22"), new BigDecimal("12.50"), new BigDecimal("2.59"), "USD", "Nasdaq"),
            new StockQuoteDTO("META", "Meta Platforms", new BigDecimal("485.10"), new BigDecimal("-2.30"), new BigDecimal("-0.47"), "USD", "Nasdaq"),
            new StockQuoteDTO("TSLA", "Tesla", new BigDecimal("248.50"), new BigDecimal("5.20"), new BigDecimal("2.14"), "USD", "Nasdaq"),
            new StockQuoteDTO("JPM", "JPMorgan Chase", new BigDecimal("195.40"), new BigDecimal("0.85"), new BigDecimal("0.44"), "USD", "NYSE")
        );
    }

    private List<StockQuoteDTO> getDemoCrypto() {
        return List.of(
            new StockQuoteDTO("BTC-USD", "Bitcoin", new BigDecimal("43250"), new BigDecimal("890"), new BigDecimal("2.1"), "USD", "Crypto"),
            new StockQuoteDTO("ETH-USD", "Ethereum", new BigDecimal("2285"), new BigDecimal("40"), new BigDecimal("1.8"), "USD", "Crypto"),
            new StockQuoteDTO("SOL-USD", "Solana", new BigDecimal("98.50"), new BigDecimal("-0.5"), new BigDecimal("-0.5"), "USD", "Crypto")
        );
    }

    public List<HistoricalQuoteDTO> getHistoricalQuotes(String symbol, int days) {
        try {
            Calendar from = Calendar.getInstance();
            Calendar to = Calendar.getInstance();
            from.add(Calendar.DAY_OF_YEAR, -days);
            Stock stock = YahooFinance.get(symbol, from, to, Interval.DAILY);
            if (stock == null || stock.getHistory() == null) return getDemoHistorical(symbol, days);
            var list = stock.getHistory().stream()
                    .map(h -> {
                        var closePrice = h.getAdjClose() != null ? h.getAdjClose() : (h.getClose() != null ? h.getClose() : BigDecimal.ZERO);
                        return new HistoricalQuoteDTO(
                                h.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                                h.getOpen(), h.getHigh(), h.getLow(), closePrice,
                                h.getVolume() != null ? h.getVolume() : 0L);
                    })
                    .sorted(Comparator.comparing(HistoricalQuoteDTO::getDate))
                    .collect(Collectors.toList());
            return list.isEmpty() ? getDemoHistorical(symbol, days) : list;
        } catch (Exception e) {
            log.warn("Historical data failed for {}: {}", symbol, e.getMessage());
            return getDemoHistorical(symbol, days);
        }
    }

    private List<HistoricalQuoteDTO> getDemoHistorical(String symbol, int days) {
        // Generate a deterministic base price per symbol so different symbols
        // have clearly different demo histories even without live data.
        int hash = Math.abs(Objects.requireNonNullElse(symbol, "DEMO").hashCode());
        BigDecimal base = BigDecimal.valueOf(50 + (hash % 200)); // 50 - 250
        List<HistoricalQuoteDTO> result = new ArrayList<>();
        for (int i = days; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            double factor = 0.9 + (1 - (double) i / days) * 0.25 + Math.sin(i / 15.0) * 0.05;
            BigDecimal close = base.multiply(BigDecimal.valueOf(factor));
            result.add(new HistoricalQuoteDTO(d, close, close, close, close, 1000000L));
        }
        return result;
    }

    /**
     * Fetch live, trending stock-related news using Finnhub's /news endpoint.
     * Falls back to a small static set if the API fails.
     */
    @SuppressWarnings("unchecked")
    public List<NewsItemDTO> getPlaceholderNews() {
        String url = finnhubBaseUrl + "/news?category=general&token=" + finnhubApiKey;
        try {
            List<Map<String, Object>> raw = restTemplate.getForObject(url, List.class);
            if (raw != null && !raw.isEmpty()) {
                List<NewsItemDTO> result = new ArrayList<>();
                for (Map<String, Object> item : raw) {
                    String title = Objects.toString(item.get("headline"), "");
                    String link = Objects.toString(item.get("url"), "");
                    String publisher = Objects.toString(item.get("source"), "");
                    String summary = Objects.toString(item.get("summary"), "");
                    Object dt = item.get("datetime");
                    LocalDateTime publishedAt;
                    if (dt instanceof Number) {
                        long epochSeconds = ((Number) dt).longValue();
                        publishedAt = LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneOffset.UTC);
                    } else {
                        publishedAt = LocalDateTime.now();
                    }
                    result.add(new NewsItemDTO(title, link, publisher, publishedAt, summary));
                }
                if (!result.isEmpty()) {
                    return result;
                }
            }
        } catch (Exception ex) {
            log.warn("Finnhub news fetch failed: {}", ex.getMessage());
        }

        // Fallback static news
        return Arrays.asList(
                new NewsItemDTO("Market Update: Stocks Rally on Fed Hints",
                        "#", "Financial Times", LocalDate.now().atStartOfDay(), "Markets gain amid dovish Fed signals."),
                new NewsItemDTO("Tech Sector Leads Gains",
                        "#", "Reuters", LocalDate.now().atStartOfDay().minusHours(2), "Major tech stocks outperform broad market."),
                new NewsItemDTO("Dividend Stocks in Focus",
                        "#", "Bloomberg", LocalDate.now().atStartOfDay().minusHours(5), "Income investors seek quality dividend payers.")
        );
    }

    private StockQuoteDTO mapToQuoteDTO(Stock stock) {
        var q = stock.getQuote();
        BigDecimal price = q.getPrice() != null ? q.getPrice() : BigDecimal.ZERO;
        BigDecimal change = q.getChange() != null ? q.getChange() : BigDecimal.ZERO;
        BigDecimal changePercent = q.getChangeInPercent() != null ? q.getChangeInPercent().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        String name = stock.getName() != null ? stock.getName() : stock.getSymbol();
        String currency = stock.getCurrency() != null ? stock.getCurrency() : "USD";
        String exchange = stock.getStockExchange() != null ? stock.getStockExchange() : "";
        return new StockQuoteDTO(
                stock.getSymbol(),
                name,
                price,
                change,
                changePercent,
                currency,
                exchange
        );
    }
}
