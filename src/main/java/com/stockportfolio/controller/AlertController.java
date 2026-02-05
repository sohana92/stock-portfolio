// File: src/main/java/com/stockportfolio/alert/AlertController.java
package com.stockportfolio.controller;

import com.stockportfolio.dto.AlertDTO;
import com.stockportfolio.service.AlertService;
import com.stockportfolio.model.alert.AlertType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping
    public ResponseEntity<AlertDTO> createAlert(@RequestBody CreateAlertRequest request) {
        AlertDTO dto = alertService.createAlert(
                request.userId, request.stockId, request.type, request.threshold);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        alertService.deleteAlert(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AlertDTO>> getAlerts(@PathVariable Long userId) {
        return ResponseEntity.ok(alertService.getAlertsByUser(userId));
    }

    @GetMapping("/user/{userId}/check")
    public ResponseEntity<List<AlertDTO>> checkAlerts(@PathVariable Long userId) {
        return ResponseEntity.ok(alertService.checkAlerts(userId));
    }

    static class CreateAlertRequest {
        public Long userId;
        public Long stockId;
        public AlertType type;
        public BigDecimal threshold;
    }
}
