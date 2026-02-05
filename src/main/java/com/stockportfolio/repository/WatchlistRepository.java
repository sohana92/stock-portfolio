// File: src/main/java/com/stockportfolio/watchlist/WatchlistRepository.java
package com.stockportfolio.repository;

import java.util.List;

import com.stockportfolio.model.watchlist.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    List<Watchlist> findByUserId(Long userId);

    boolean existsByUserIdAndStockId(Long userId, Long stockId);

    void deleteByUserIdAndStockId(Long userId, Long stockId);
}
