// File: src/main/java/com/stockportfolio/stock/StockRepository.java
package com.stockportfolio.stock;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySymbol(String symbol);
}