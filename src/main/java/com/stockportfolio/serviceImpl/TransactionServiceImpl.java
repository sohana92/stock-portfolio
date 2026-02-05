// File: src/main/java/com/stockportfolio/transaction/TransactionServiceImpl.java
package com.stockportfolio.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.service.HoldingService;
import com.stockportfolio.service.TransactionService;
import com.stockportfolio.model.stock.Stock;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.model.transaction.Transaction;
import com.stockportfolio.dto.TransactionDTO;
import com.stockportfolio.repository.TransactionRepository;
import com.stockportfolio.model.transaction.TransactionType;
import com.stockportfolio.model.user.User;
import com.stockportfolio.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final HoldingService holdingService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  UserRepository userRepository,
                                  StockRepository stockRepository,
                                  HoldingService holdingService) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.holdingService = holdingService;
    }

    @Override
    public TransactionDTO recordTransaction(TransactionDTO dto) {
        if (dto.getType() == null) {
            throw new IllegalArgumentException("Transaction type is required (BUY, SELL, DIVIDEND, or DEPOSIT)");
        }

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + dto.getUserId()));

        Stock stock = null;
        if (dto.getStockId() != null) {
            stock = stockRepository.findById(dto.getStockId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock not found: " + dto.getStockId()));
        }

        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setStock(stock);
        tx.setType(dto.getType());
        tx.setStockType(dto.getStockType());
        tx.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : BigDecimal.ZERO);
        tx.setPrice(dto.getPrice());
        tx.setDate(dto.getDate() != null ? dto.getDate() : LocalDateTime.now());

        Transaction saved = transactionRepository.save(tx);

        // For BUY, update holdings
        if (saved.getType() == TransactionType.BUY && saved.getStock() != null) {
            holdingService.buyStock(saved.getUser().getId(),
                    saved.getStock().getId(), saved.getQuantity(), saved.getPrice());
        }

        // For SELL, reduce holdings
        if (saved.getType() == TransactionType.SELL && saved.getStock() != null) {
            holdingService.sellStock(saved.getUser().getId(),
                    saved.getStock().getId(), saved.getQuantity(), saved.getPrice());
        }

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByUser(Long userId) {
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByDateDesc(userId);
        List<TransactionDTO> result = new ArrayList<>();
        for (Transaction tx : transactions) {
            result.add(mapToDto(tx));
        }
        return result;
    }

    private TransactionDTO mapToDto(Transaction tx) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(tx.getId());
        dto.setUserId(tx.getUser().getId());
        if (tx.getStock() != null) {
            dto.setStockId(tx.getStock().getId());
            dto.setStockSymbol(tx.getStock().getSymbol());
        }
        dto.setType(tx.getType());
        dto.setStockType(tx.getStockType());
        dto.setQuantity(tx.getQuantity());
        dto.setPrice(tx.getPrice());
        dto.setDate(tx.getDate());
        dto.setProfitLoss(null); // Can be computed per transaction type if needed
        return dto;
    }
}
