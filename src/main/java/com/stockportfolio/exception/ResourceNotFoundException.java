// File: src/main/java/com/stockportfolio/exception/ResourceNotFoundException.java
package com.stockportfolio.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}