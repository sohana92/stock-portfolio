// File: src/main/java/com/stockportfolio/user/UserRepository.java
package com.stockportfolio.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}