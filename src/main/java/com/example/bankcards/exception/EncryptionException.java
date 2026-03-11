package com.example.bankcards.exception;

/**
 * Исключение, выбрасываемое при ошибках шифрования/дешифрования.
 */
public class EncryptionException extends RuntimeException {
    public EncryptionException(String message) {
        super(message);
    }

    public EncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
