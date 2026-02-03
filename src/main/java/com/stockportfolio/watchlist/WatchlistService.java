// File: src/main/java/com/stockportfolio/watchlist/WatchlistService.java
package com.stockportfolio.watchlist;

import java.util.List;

public interface WatchlistService {

    WatchlistDTO addToWatchlist(Long userId, Long stockId);

    void removeFromWatchlist(Long userId, Long stockId);

    List<WatchlistDTO> getWatchlist(Long userId);
}
