// File: src/main/java/com/stockportfolio/watchlist/WatchlistService.java
package com.stockportfolio.service;

import com.stockportfolio.dto.WatchlistDTO;

import java.util.List;

public interface WatchlistService {

    WatchlistDTO addToWatchlist(Long userId, Long stockId);

    void removeFromWatchlist(Long userId, Long stockId);

    List<WatchlistDTO> getWatchlist(Long userId);
}
