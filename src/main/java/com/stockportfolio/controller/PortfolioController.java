// File: src/main/java/com/stockportfolio/portfolio/PortfolioController.java
package com.stockportfolio.controller;

import java.util.List;

import com.stockportfolio.dto.DiversificationDTO;
import com.stockportfolio.dto.DividendSummaryDTO;
import com.stockportfolio.dto.PortfolioPerformancePointDTO;
import com.stockportfolio.dto.PortfolioSummaryDTO;
import com.stockportfolio.service.PortfolioService;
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

    @GetMapping("/{userId}/performance")
    public ResponseEntity<List<PortfolioPerformancePointDTO>> getPerformance(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "90") int days) {
        return ResponseEntity.ok(portfolioService.getPerformanceHistory(userId, days));
    }
}