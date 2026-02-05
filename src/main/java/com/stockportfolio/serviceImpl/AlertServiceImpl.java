// File: src/main/java/com/stockportfolio/alert/AlertServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.stockportfolio.model.alert.Alert;
import com.stockportfolio.dto.AlertDTO;
import com.stockportfolio.repository.AlertRepository;
import com.stockportfolio.model.alert.AlertType;
import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.service.HoldingService;
import com.stockportfolio.service.AlertService;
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
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final LiveStockService liveStockService;
    private final HoldingService holdingService;

    public AlertServiceImpl(AlertRepository alertRepository,
                            UserRepository userRepository,
                            StockRepository stockRepository,
                            LiveStockService liveStockService,
                            HoldingService holdingService) {
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.liveStockService = liveStockService;
        this.holdingService = holdingService;
    }

    @Override
    public AlertDTO createAlert(Long userId, Long stockId, AlertType type, BigDecimal threshold) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found: " + stockId));

        Alert alert = new Alert();
        alert.setUser(user);
        alert.setStock(stock);
        alert.setType(type);
        alert.setThreshold(threshold);
        Alert saved = alertRepository.save(alert);
        return mapToDto(saved);
    }

    @Override
    public void deleteAlert(Long alertId) {
        alertRepository.deleteById(alertId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertDTO> getAlertsByUser(Long userId) {
        List<Alert> alerts = alertRepository.findByUserId(userId);
        List<AlertDTO> result = new ArrayList<>();
        for (Alert a : alerts) {
            result.add(mapToDto(a));
        }
        return result;
    }

    @Override
    public List<AlertDTO> checkAlerts(Long userId) {
        List<Alert> alerts = alertRepository.findByUserIdAndTriggeredFalse(userId);
        List<AlertDTO> triggered = new ArrayList<>();

        for (Alert alert : alerts) {
            boolean shouldTrigger = false;
            String symbol = alert.getStock().getSymbol();

            if (alert.getType() == AlertType.PRICE_ABOVE || alert.getType() == AlertType.PRICE_BELOW) {
                LiveStockPriceDTO live = liveStockService.fetchLivePrice(symbol);
                BigDecimal price = live.getCurrentPrice();
                if (alert.getType() == AlertType.PRICE_ABOVE && price.compareTo(alert.getThreshold()) >= 0) {
                    shouldTrigger = true;
                } else if (alert.getType() == AlertType.PRICE_BELOW && price.compareTo(alert.getThreshold()) <= 0) {
                    shouldTrigger = true;
                }
            } else if (alert.getType() == AlertType.PNL_ABOVE || alert.getType() == AlertType.PNL_BELOW) {
                var holdings = holdingService.getHoldingsByUser(userId);
                BigDecimal totalPnl = BigDecimal.ZERO;
                for (var h : holdings) {
                    if (symbol.equals(h.getStockSymbol()) && h.getProfitLoss() != null) {
                        totalPnl = totalPnl.add(h.getProfitLoss());
                        break;
                    }
                }
                if (alert.getType() == AlertType.PNL_ABOVE && totalPnl.compareTo(alert.getThreshold()) >= 0) {
                    shouldTrigger = true;
                } else if (alert.getType() == AlertType.PNL_BELOW && totalPnl.compareTo(alert.getThreshold()) <= 0) {
                    shouldTrigger = true;
                }
            }

            if (shouldTrigger) {
                alert.setTriggered(true);
                alertRepository.save(alert);
                AlertDTO dto = mapToDto(alert);
                dto.setTriggered(true);
                triggered.add(dto);
            }
        }
        return triggered;
    }

    private AlertDTO mapToDto(Alert alert) {
        AlertDTO dto = new AlertDTO();
        dto.setId(alert.getId());
        dto.setUserId(alert.getUser().getId());
        dto.setStockId(alert.getStock().getId());
        dto.setStockSymbol(alert.getStock().getSymbol());
        dto.setType(alert.getType());
        dto.setThreshold(alert.getThreshold());
        dto.setTriggered(alert.isTriggered());
        return dto;
    }
}
