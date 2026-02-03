// File: src/main/java/com/stockportfolio/watchlist/WatchlistRepository.java
package com.stockportfolio.watchlist;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    List<Watchlist> findByUserId(Long userId);

    boolean existsByUserIdAndStockId(Long userId, Long stockId);

    void deleteByUserIdAndStockId(Long userId, Long stockId);
}
