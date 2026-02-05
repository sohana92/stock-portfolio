// File: src/main/java/com/stockportfolio/stock/StockServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.util.List;

import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.service.LiveStockService;
import com.stockportfolio.service.StockService;
import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final LiveStockService liveStockService;

    public StockServiceImpl(StockRepository stockRepository,
                            LiveStockService liveStockService) {
        this.stockRepository = stockRepository;
        this.liveStockService = liveStockService;
    }

    @Override
    public Stock createStock(Stock stock) {
        return stockRepository.save(stock);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Stock getStockBySymbol(String symbol) {
        return stockRepository.findBySymbol(symbol)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Stock not found with symbol: " + symbol));
    }

    @Override
    @Transactional(readOnly = true)
    public LiveStockPriceDTO getLivePriceBySymbol(String symbol) {
        stockRepository.findBySymbol(symbol)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Stock not found with symbol: " + symbol));

        return liveStockService.fetchLivePrice(symbol);
    }
}



