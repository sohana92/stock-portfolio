// File: src/main/java/com/stockportfolio/watchlist/WatchlistServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.util.ArrayList;
import java.util.List;

import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.service.WatchlistService;
import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.service.LiveStockService;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.model.user.User;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.model.watchlist.Watchlist;
import com.stockportfolio.dto.WatchlistDTO;
import com.stockportfolio.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WatchlistServiceImpl implements WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final LiveStockService liveStockService;

    public WatchlistServiceImpl(WatchlistRepository watchlistRepository,
                                UserRepository userRepository,
                                StockRepository stockRepository,
                                LiveStockService liveStockService) {
        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.liveStockService = liveStockService;
    }

    @Override
    public WatchlistDTO addToWatchlist(Long userId, Long stockId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found: " + stockId));

        if (watchlistRepository.existsByUserIdAndStockId(userId, stockId)) {
            throw new IllegalArgumentException("Stock already in watchlist");
        }

        Watchlist wl = new Watchlist();
        wl.setUser(user);
        wl.setStock(stock);
        Watchlist saved = watchlistRepository.save(wl);
        return mapToDto(saved);
    }

    @Override
    public void removeFromWatchlist(Long userId, Long stockId) {
        watchlistRepository.deleteByUserIdAndStockId(userId, stockId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WatchlistDTO> getWatchlist(Long userId) {
        List<Watchlist> list = watchlistRepository.findByUserId(userId);
        List<WatchlistDTO> result = new ArrayList<>();
        for (Watchlist wl : list) {
            result.add(mapToDto(wl));
        }
        return result;
    }

    private WatchlistDTO mapToDto(Watchlist wl) {
        LiveStockPriceDTO live = liveStockService.fetchLivePrice(wl.getStock().getSymbol());
        WatchlistDTO dto = new WatchlistDTO();
        dto.setId(wl.getId());
        dto.setUserId(wl.getUser().getId());
        dto.setStockId(wl.getStock().getId());
        dto.setStockSymbol(wl.getStock().getSymbol());
        dto.setCompanyName(wl.getStock().getCompanyName());
        dto.setCurrentPrice(live.getCurrentPrice());
        dto.setDayChange(live.getDayChange());
        dto.setPercentChange(live.getPercentageChange());
        return dto;
    }
}
