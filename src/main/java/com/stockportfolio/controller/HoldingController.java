package com.stockportfolio.controller;

import com.stockportfolio.dto.HoldingDTO;
import com.stockportfolio.service.HoldingService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/holdings")
@CrossOrigin(origins = "*")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    static class TradeRequest {

        @NotNull
        public Long userId;

        @NotNull
        public Long stockId;

        @NotNull
        @Positive
        public BigDecimal quantity;

        @NotNull
        @Positive
        public BigDecimal price;
    }

    @PostMapping("/buy")
    public ResponseEntity<HoldingDTO> buyStock(@RequestBody TradeRequest request) {
        HoldingDTO dto = holdingService.buyStock(
                request.userId, request.stockId, request.quantity, request.price);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/sell")
    public ResponseEntity<HoldingDTO> sellStock(@RequestBody TradeRequest request) {
        HoldingDTO dto = holdingService.sellStock(
                request.userId, request.stockId, request.quantity, request.price);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<HoldingDTO>> getHoldingsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(holdingService.getHoldingsByUser(userId));
    }
}
