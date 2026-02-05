// File: src/main/java/com/stockportfolio/holding/HoldingServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.model.holding.Holding;
import com.stockportfolio.dto.HoldingDTO;
import com.stockportfolio.repository.HoldingRepository;
import com.stockportfolio.service.HoldingService;
import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.service.LiveStockService;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.model.user.User;
import com.stockportfolio.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HoldingServiceImpl implements HoldingService {

    private final HoldingRepository holdingRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final LiveStockService liveStockService;

    public HoldingServiceImpl(HoldingRepository holdingRepository,
                              UserRepository userRepository,
                              StockRepository stockRepository,
                              LiveStockService liveStockService) {
        this.holdingRepository = holdingRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.liveStockService = liveStockService;
    }

    @Override
    public HoldingDTO buyStock(Long userId, Long stockId, BigDecimal quantity, BigDecimal price) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found: " + stockId));

        List<Holding> holdings = holdingRepository.findByUserId(userId);

        Holding holding = holdings.stream()
                .filter(h -> h.getStock().getId().equals(stockId))
                .findFirst()
                .orElse(null);

        if (holding == null) {
            holding = new Holding();
            holding.setUser(user);
            holding.setStock(stock);
            holding.setQuantity(quantity);
            holding.setAvgBuyPrice(price);
        } else {
            BigDecimal oldQuantity = holding.getQuantity();
            BigDecimal oldAvgPrice = holding.getAvgBuyPrice();
            BigDecimal totalCost = oldAvgPrice.multiply(oldQuantity)
                    .add(price.multiply(quantity));
            BigDecimal newQuantity = oldQuantity.add(quantity);
            BigDecimal newAvgPrice = totalCost.divide(newQuantity, 4, RoundingMode.HALF_UP);

            holding.setQuantity(newQuantity);
            holding.setAvgBuyPrice(newAvgPrice);
        }

        Holding saved = holdingRepository.save(holding);
        return mapToDtoWithLivePrice(saved);
    }

    @Override
    public HoldingDTO sellStock(Long userId, Long stockId, BigDecimal quantity, BigDecimal price) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found: " + stockId));

        Holding holding = holdingRepository.findByUserIdAndStockId(userId, stockId)
                .orElseThrow(() -> new ResourceNotFoundException("No holding found for stock: " + stock.getSymbol()));

        BigDecimal currentQty = holding.getQuantity();
        if (quantity.compareTo(currentQty) > 0) {
            throw new IllegalArgumentException("Cannot sell more than owned. Owned: " + currentQty + ", Requested: " + quantity);
        }

        BigDecimal newQty = currentQty.subtract(quantity);
        if (newQty.compareTo(BigDecimal.ZERO) <= 0) {
            holdingRepository.delete(holding);
            return null;
        }

        holding.setQuantity(newQty);
        Holding saved = holdingRepository.save(holding);
        return mapToDtoWithLivePrice(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoldingDTO> getHoldingsByUser(Long userId) {
        List<Holding> holdings = holdingRepository.findByUserId(userId);
        List<HoldingDTO> result = new ArrayList<>();
        for (Holding holding : holdings) {
            result.add(mapToDtoWithLivePrice(holding));
        }
        return result;
    }

    private HoldingDTO mapToDtoWithLivePrice(Holding holding) {
        LiveStockPriceDTO livePrice = liveStockService.fetchLivePrice(holding.getStock().getSymbol());
        BigDecimal currentPrice = livePrice.getCurrentPrice();
        BigDecimal currentValue = currentPrice.multiply(holding.getQuantity());
        BigDecimal invested = holding.getAvgBuyPrice().multiply(holding.getQuantity());
        BigDecimal profitLoss = currentValue.subtract(invested);

        HoldingDTO dto = new HoldingDTO();
        dto.setId(holding.getId());
        dto.setUserId(holding.getUser().getId());
        dto.setStockId(holding.getStock().getId());
        dto.setStockSymbol(holding.getStock().getSymbol());
        dto.setCompanyName(holding.getStock().getCompanyName());
        dto.setQuantity(holding.getQuantity());
        dto.setAvgBuyPrice(holding.getAvgBuyPrice());
        dto.setCurrentPrice(currentPrice);
        dto.setCurrentValue(currentValue);
        dto.setProfitLoss(profitLoss);
        return dto;
    }
}