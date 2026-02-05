// File: src/main/java/com/stockportfolio/holding/HoldingService.java
package com.stockportfolio.service;

import com.stockportfolio.dto.HoldingDTO;

import java.math.BigDecimal;
import java.util.List;

public interface HoldingService {

    /**
     * Buy stock - creates or updates a holding.
     */
    HoldingDTO buyStock(Long userId, Long stockId, BigDecimal quantity, BigDecimal price);

    /**
     * Sell stock - reduces or removes holding.
     */
    HoldingDTO sellStock(Long userId, Long stockId, BigDecimal quantity, BigDecimal price);

    List<HoldingDTO> getHoldingsByUser(Long userId);
}