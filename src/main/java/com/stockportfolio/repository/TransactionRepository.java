// File: src/main/java/com/stockportfolio/transaction/TransactionRepository.java
package com.stockportfolio.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.stockportfolio.model.transaction.Transaction;
import com.stockportfolio.model.transaction.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    List<Transaction> findByUserIdAndType(Long userId, TransactionType type);

    List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDateTime from, LocalDateTime to);
}