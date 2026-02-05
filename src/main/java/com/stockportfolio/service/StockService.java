// File: src/main/java/com/stockportfolio/stock/StockService.java
package com.stockportfolio.service;

import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.model.stock.Stock;

import java.util.List;

public interface StockService {

    Stock createStock(Stock stock);

    List<Stock> getAllStocks();

    LiveStockPriceDTO getLivePriceBySymbol(String symbol);

    Stock getStockBySymbol(String symbol);


}