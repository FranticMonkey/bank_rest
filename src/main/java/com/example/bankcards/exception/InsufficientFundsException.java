package com.example.bankcards.exception;

/**
 * Исключение при недостатке средств на счёте.
 */
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
