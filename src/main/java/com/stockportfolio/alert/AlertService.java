// File: src/main/java/com/stockportfolio/alert/AlertService.java
package com.stockportfolio.alert;

import java.math.BigDecimal;
import java.util.List;

public interface AlertService {

    AlertDTO createAlert(Long userId, Long stockId, AlertType type, BigDecimal threshold);

    void deleteAlert(Long alertId);

    List<AlertDTO> getAlertsByUser(Long userId);

    List<AlertDTO> checkAlerts(Long userId);
}
