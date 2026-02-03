// File: src/main/java/com/stockportfolio/portfolio/PortfolioController.java
package com.stockportfolio.portfolio;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/{userId}/summary")
    public ResponseEntity<PortfolioSummaryDTO> getPortfolioSummary(@PathVariable Long userId) {
        return ResponseEntity.ok(portfolioService.getPortfolioSummary(userId));
    }

    @GetMapping("/{userId}/diversification")
    public ResponseEntity<List<DiversificationDTO>> getDiversification(@PathVariable Long userId) {
        return ResponseEntity.ok(portfolioService.getDiversification(userId));
    }

    @GetMapping("/{userId}/dividends")
    public ResponseEntity<List<DividendSummaryDTO>> getDividendAnalytics(@PathVariable Long userId) {
        return ResponseEntity.ok(portfolioService.getDividendAnalytics(userId));
    }
}