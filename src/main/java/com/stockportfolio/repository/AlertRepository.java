// File: src/main/java/com/stockportfolio/alert/AlertRepository.java
package com.stockportfolio.repository;

import java.util.List;

import com.stockportfolio.model.alert.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByUserId(Long userId);

    List<Alert> findByUserIdAndTriggeredFalse(Long userId);
}
