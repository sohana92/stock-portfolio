// File: src/main/java/com/stockportfolio/portfolio/PortfolioService.java
package com.stockportfolio.portfolio;

import java.util.List;

public interface PortfolioService {

    PortfolioSummaryDTO getPortfolioSummary(Long userId);

    List<DiversificationDTO> getDiversification(Long userId);

    List<DividendSummaryDTO> getDividendAnalytics(Long userId);
}