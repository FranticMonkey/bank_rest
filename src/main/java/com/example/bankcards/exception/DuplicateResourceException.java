package com.example.bankcards.exception;

/**
 * Исключение, указывающее на попытку создания существующего ресурса.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
