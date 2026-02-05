// File: src/main/java/com/stockportfolio/portfolio/PortfolioServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import com.stockportfolio.model.holding.Holding;
import com.stockportfolio.repository.HoldingRepository;
import com.stockportfolio.dto.DiversificationDTO;
import com.stockportfolio.dto.DividendSummaryDTO;
import com.stockportfolio.dto.LiveStockPriceDTO;
import com.stockportfolio.dto.PortfolioPerformancePointDTO;
import com.stockportfolio.dto.PortfolioSummaryDTO;
import com.stockportfolio.service.PortfolioService;
import com.stockportfolio.service.LiveStockService;
import com.stockportfolio.model.stock.Sector;
import com.stockportfolio.model.transaction.Transaction;
import com.stockportfolio.repository.TransactionRepository;
import com.stockportfolio.model.transaction.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PortfolioServiceImpl implements PortfolioService {

    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;
    private final LiveStockService liveStockService;

    public PortfolioServiceImpl(HoldingRepository holdingRepository,
                                TransactionRepository transactionRepository,
                                LiveStockService liveStockService) {
        this.holdingRepository = holdingRepository;
        this.transactionRepository = transactionRepository;
        this.liveStockService = liveStockService;
    }

    @Override
    public PortfolioSummaryDTO getPortfolioSummary(Long userId) {
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByDateDesc(userId);
        BigDecimal invested = BigDecimal.ZERO;

        for (Transaction tx : transactions) {
            if (tx.getType() == TransactionType.BUY || tx.getType() == TransactionType.DEPOSIT) {
                BigDecimal qty = tx.getQuantity() != null ? tx.getQuantity() : BigDecimal.ONE;
                invested = invested.add(tx.getPrice().multiply(qty));
            } else if (tx.getType() == TransactionType.SELL || tx.getType() == TransactionType.DIVIDEND) {
                BigDecimal qty = tx.getQuantity() != null ? tx.getQuantity() : BigDecimal.ONE;
                invested = invested.subtract(tx.getPrice().multiply(qty));
            }
        }

        List<Holding> holdings = holdingRepository.findByUserId(userId);
        BigDecimal currentValue = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            LiveStockPriceDTO live = liveStockService.fetchLivePrice(holding.getStock().getSymbol());
            BigDecimal price = live.getCurrentPrice();
            currentValue = currentValue.add(price.multiply(holding.getQuantity()));
        }

        BigDecimal profitLoss = currentValue.subtract(invested);

        return new PortfolioSummaryDTO(userId, invested, currentValue, profitLoss);
    }

    @Override
    public List<DiversificationDTO> getDiversification(Long userId) {
        List<Holding> holdings = holdingRepository.findByUserId(userId);
        Map<Sector, BigDecimal> sectorValueMap = new HashMap<>();
        BigDecimal totalValue = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            Sector sector = holding.getStock().getSector();
            LiveStockPriceDTO live = liveStockService.fetchLivePrice(holding.getStock().getSymbol());
            BigDecimal value = live.getCurrentPrice().multiply(holding.getQuantity());

            sectorValueMap.put(sector, sectorValueMap.getOrDefault(sector, BigDecimal.ZERO).add(value));
            totalValue = totalValue.add(value);
        }

        List<DiversificationDTO> result = new ArrayList<>();
        for (Map.Entry<Sector, BigDecimal> entry : sectorValueMap.entrySet()) {
            BigDecimal percentage = BigDecimal.ZERO;
            if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
                percentage = entry.getValue()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalValue, 2, RoundingMode.HALF_UP);
            }
            result.add(new DiversificationDTO(entry.getKey(), entry.getValue(), percentage));
        }

        return result;
    }

    @Override
    public List<DividendSummaryDTO> getDividendAnalytics(Long userId) {
        List<Transaction> dividends = transactionRepository.findByUserIdAndType(userId, TransactionType.DIVIDEND);

        Map<Integer, BigDecimal> yearAmountMap = new HashMap<>();
        for (Transaction tx : dividends) {
            int year = tx.getDate().getYear();
            BigDecimal qty = tx.getQuantity() != null ? tx.getQuantity() : BigDecimal.ONE;
            BigDecimal amount = tx.getPrice().multiply(qty);
            yearAmountMap.put(year, yearAmountMap.getOrDefault(year, BigDecimal.ZERO).add(amount));
        }

        List<Integer> years = yearAmountMap.keySet().stream().sorted().collect(Collectors.toList());
        List<DividendSummaryDTO> result = new ArrayList<>();

        BigDecimal cumulative = BigDecimal.ZERO;
        for (Integer year : years) {
            BigDecimal amount = yearAmountMap.get(year);
            cumulative = cumulative.add(amount);
            result.add(new DividendSummaryDTO(year, amount, cumulative));
        }

        return result;
    }

    @Override
    public List<PortfolioPerformancePointDTO> getPerformanceHistory(Long userId, int days) {
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByDateDesc(userId);
        if (transactions.isEmpty()) {
            return Collections.emptyList();
        }

        // Oldest first
        transactions.sort(Comparator.comparing(Transaction::getDate));

        List<PortfolioPerformancePointDTO> points = new ArrayList<>();
        BigDecimal invested = BigDecimal.ZERO;

        for (Transaction tx : transactions) {
            BigDecimal qty = tx.getQuantity() != null ? tx.getQuantity() : BigDecimal.ONE;
            if (tx.getType() == TransactionType.BUY || tx.getType() == TransactionType.DEPOSIT) {
                invested = invested.add(tx.getPrice().multiply(qty));
            } else if (tx.getType() == TransactionType.SELL || tx.getType() == TransactionType.DIVIDEND) {
                invested = invested.subtract(tx.getPrice().multiply(qty));
            }
            LocalDate d = tx.getDate().toLocalDate();
            // Approximate current value by using up-to-date summary profit/loss proportionally
            PortfolioSummaryDTO summary = getPortfolioSummary(userId);
            BigDecimal currentValue = invested.add(summary.getProfitLoss() != null ? summary.getProfitLoss() : BigDecimal.ZERO);
            points.add(new PortfolioPerformancePointDTO(d, invested, currentValue));
        }

        if (days > 0) {
            LocalDate cutoff = LocalDate.now().minusDays(days);
            points.removeIf(p -> p.getDate().isBefore(cutoff));
        }

        return points;
    }
}