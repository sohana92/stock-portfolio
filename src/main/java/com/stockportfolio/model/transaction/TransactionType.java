// File: src/main/java/com/stockportfolio/transaction/TransactionType.java
package com.stockportfolio.model.transaction;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TransactionType {
    BUY,
    SELL,
    DIVIDEND,
    DEPOSIT;

    @JsonCreator
    public static TransactionType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TransactionType.valueOf(value.trim().toUpperCase());
    }

    @JsonValue
    public String toValue() {
        return this.name();
    }
}