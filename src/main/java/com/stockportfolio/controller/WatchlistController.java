// File: src/main/java/com/stockportfolio/watchlist/WatchlistController.java
package com.stockportfolio.controller;

import java.util.List;

import com.stockportfolio.dto.WatchlistDTO;
import com.stockportfolio.service.WatchlistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @PostMapping
    public ResponseEntity<WatchlistDTO> addToWatchlist(@RequestBody AddRequest request) {
        WatchlistDTO dto = watchlistService.addToWatchlist(request.userId, request.stockId);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @DeleteMapping("/user/{userId}/stock/{stockId}")
    public ResponseEntity<Void> removeFromWatchlist(@PathVariable Long userId, @PathVariable Long stockId) {
        watchlistService.removeFromWatchlist(userId, stockId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WatchlistDTO>> getWatchlist(@PathVariable Long userId) {
        return ResponseEntity.ok(watchlistService.getWatchlist(userId));
    }

    static class AddRequest {
        public Long userId;
        public Long stockId;
    }
}
