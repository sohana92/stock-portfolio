// File: src/main/java/com/stockportfolio/user/UserService.java
package com.stockportfolio.service;

import com.stockportfolio.dto.UserDTO;

import java.util.List;

public interface UserService {

    UserDTO createUser(UserDTO userDTO);

    UserDTO getUserById(Long id);

    List<UserDTO> getAllUsers();
}