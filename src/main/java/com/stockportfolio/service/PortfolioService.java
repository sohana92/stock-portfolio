// File: src/main/java/com/stockportfolio/portfolio/PortfolioService.java
package com.stockportfolio.service;

import com.stockportfolio.dto.DiversificationDTO;
import com.stockportfolio.dto.DividendSummaryDTO;
import com.stockportfolio.dto.PortfolioPerformancePointDTO;
import com.stockportfolio.dto.PortfolioSummaryDTO;

import java.util.List;

public interface PortfolioService {

    PortfolioSummaryDTO getPortfolioSummary(Long userId);

    List<DiversificationDTO> getDiversification(Long userId);

    List<DividendSummaryDTO> getDividendAnalytics(Long userId);

    /**
     * Simple time series of portfolio invested amount and current value.
     * This is an approximation based on transaction history and current prices.
     */
    List<PortfolioPerformancePointDTO> getPerformanceHistory(Long userId, int days);
}