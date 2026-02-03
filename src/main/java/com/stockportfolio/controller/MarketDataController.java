package com.stockportfolio.controller;

import com.stockportfolio.service.dto.FxQuoteDTO;
import com.stockportfolio.service.dto.HistoricalQuoteDTO;
import com.stockportfolio.service.dto.NewsItemDTO;
import com.stockportfolio.service.dto.StockQuoteDTO;
import com.stockportfolio.service.YahooFinanceDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
@CrossOrigin(origins = "*")
public class MarketDataController {

    private final YahooFinanceDataService yahooFinanceDataService;

    public MarketDataController(YahooFinanceDataService yahooFinanceDataService) {
        this.yahooFinanceDataService = yahooFinanceDataService;
    }

    @GetMapping("/trending")
    public ResponseEntity<List<StockQuoteDTO>> getTrendingStocks() {
        return ResponseEntity.ok(yahooFinanceDataService.getTrendingStocks());
    }

    @GetMapping("/stocks/quote/{symbol}")
    public ResponseEntity<StockQuoteDTO> getStockQuote(@PathVariable String symbol) {
        StockQuoteDTO quote = yahooFinanceDataService.getStockQuote(symbol);
        return quote != null ? ResponseEntity.ok(quote) : ResponseEntity.notFound().build();
    }

    @GetMapping("/stocks/quotes")
    public ResponseEntity<List<StockQuoteDTO>> getMultipleQuotes(@RequestParam String symbols) {
        String[] arr = symbols.split(",");
        return ResponseEntity.ok(yahooFinanceDataService.getMultipleStockQuotes(arr));
    }

    @GetMapping("/stocks/{symbol}/history")
    public ResponseEntity<List<HistoricalQuoteDTO>> getHistoricalData(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "365") int days) {
        return ResponseEntity.ok(yahooFinanceDataService.getHistoricalQuotes(symbol, days));
    }

    @GetMapping("/forex")
    public ResponseEntity<List<FxQuoteDTO>> getForexRates() {
        return ResponseEntity.ok(yahooFinanceDataService.getForexRates());
    }

    @GetMapping("/crypto")
    public ResponseEntity<List<StockQuoteDTO>> getCryptoQuotes() {
        return ResponseEntity.ok(yahooFinanceDataService.getCryptoQuotes());
    }

    @GetMapping("/mutual-funds")
    public ResponseEntity<List<StockQuoteDTO>> getMutualFundQuotes() {
        return ResponseEntity.ok(yahooFinanceDataService.getMutualFundQuotes());
    }

    @GetMapping("/news")
    public ResponseEntity<List<NewsItemDTO>> getNews() {
        return ResponseEntity.ok(yahooFinanceDataService.getPlaceholderNews());
    }
}
