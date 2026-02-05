// File: src/main/java/com/stockportfolio/user/UserRepository.java
package com.stockportfolio.repository;

import com.stockportfolio.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}