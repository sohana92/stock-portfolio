// File: src/main/java/com/stockportfolio/holding/HoldingRepository.java
package com.stockportfolio.repository;

import java.util.List;

import com.stockportfolio.model.holding.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    List<Holding> findByUserId(Long userId);

    java.util.Optional<Holding> findByUserIdAndStockId(Long userId, Long stockId);
}