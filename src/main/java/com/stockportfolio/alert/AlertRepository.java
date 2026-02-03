// File: src/main/java/com/stockportfolio/alert/AlertRepository.java
package com.stockportfolio.alert;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByUserId(Long userId);

    List<Alert> findByUserIdAndTriggeredFalse(Long userId);
}
