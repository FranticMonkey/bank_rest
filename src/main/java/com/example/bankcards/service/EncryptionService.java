package com.example.bankcards.service;

import com.example.bankcards.exception.EncryptionException;

/**
 * Сервис для шифрования и дешифрования конфиденциальных данных,
 * таких как номера банковских карт.
 * Использует симметричное шифрование AES-GCM.
 */
public interface EncryptionService {
    /**
     * Зашифровать строку (номер карты).
     */
    /**
     * Шифрует переданную строку.
     *
     * @param plainText открытый текст (номер карты)
     * @return зашифрованная строка в формате Base64
     * @throws EncryptionException если произошла ошибка шифрования
     */
    String encrypt(String plainText);

    /**
     * Расшифровать строку.
     */
    /**
     * Дешифрует переданную строку.
     *
     * @param encryptedText зашифрованная строка в формате Base64
     * @return расшифрованный текст
     * @throws EncryptionException если произошла ошибка дешифрования
     */
    String decrypt(String encryptedText);
}
