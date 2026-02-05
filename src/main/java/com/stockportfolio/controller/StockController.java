// File: src/main/java/com/stockportfolio/stock/StockController.java
package com.stockportfolio.controller;

import java.util.List;

import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.service.StockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public ResponseEntity<List<Stock>> getAllStocks() {
        return ResponseEntity.ok(stockService.getAllStocks());
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<Stock> getStockBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(stockService.getStockBySymbol(symbol));
    }

    @GetMapping("/{symbol}/live")
    public ResponseEntity<LiveStockPriceDTO> getLivePrice(@PathVariable String symbol) {
        return ResponseEntity.ok(stockService.getLivePriceBySymbol(symbol));
    }

    @PostMapping
    public ResponseEntity<Stock> createStock(@RequestBody Stock stock) {
        Stock created = stockService.createStock(stock);
        return ResponseEntity.ok(created);
    }
}
