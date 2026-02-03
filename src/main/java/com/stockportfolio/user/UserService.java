// File: src/main/java/com/stockportfolio/user/UserService.java
package com.stockportfolio.user;

public interface UserService {

    UserDTO createUser(UserDTO userDTO);

    UserDTO getUserById(Long id);
}