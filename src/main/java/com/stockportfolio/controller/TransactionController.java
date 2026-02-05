// File: src/main/java/com/stockportfolio/transaction/TransactionController.java
package com.stockportfolio.controller;

import java.util.List;

import com.stockportfolio.dto.TransactionDTO;
import com.stockportfolio.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionDTO> recordTransaction(@Valid @RequestBody TransactionDTO dto) {
        TransactionDTO saved = transactionService.recordTransaction(dto);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getTransactionsByUser(userId));
    }
}