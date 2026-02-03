// File: src/main/java/com/stockportfolio/stock/StockService.java
package com.stockportfolio.stock;

import java.util.List;

public interface StockService {

    Stock createStock(Stock stock);

    List<Stock> getAllStocks();

    LiveStockPriceDTO getLivePriceBySymbol(String symbol);

    Stock getStockBySymbol(String symbol);


}