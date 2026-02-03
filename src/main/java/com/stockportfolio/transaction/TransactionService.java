// File: src/main/java/com/stockportfolio/transaction/TransactionService.java
package com.stockportfolio.transaction;

import java.util.List;

public interface TransactionService {

    TransactionDTO recordTransaction(TransactionDTO dto);

    List<TransactionDTO> getTransactionsByUser(Long userId);
}