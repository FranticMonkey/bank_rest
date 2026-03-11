package com.example.bankcards.service.impl;

import com.example.bankcards.exception.EncryptionException;
import com.example.bankcards.service.EncryptionService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Реализация сервиса шифрования на основе AES-GCM.
 * Ключ шифрования задаётся через конфигурацию (encryption.secret-key) в формате Base64.
 */
@Slf4j
@Service
public class EncryptionServiceImpl implements EncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private final SecretKey secretKey;

    /**
     * Конструктор, инициализирующий ключ шифрования из Base64-строки.
     *
     * @param base64Key ключ в формате Base64 (ожидается 32 байта)
     * @throws EncryptionException если ключ не может быть декодирован
     */
    public EncryptionServiceImpl(@Value("${encryption.secret-key}") String base64Key) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(base64Key);
            this.secretKey = new SecretKeySpec(decodedKey, "AES");
            log.info("EncryptionService инициализирован с ключом AES-256");
        } catch (IllegalArgumentException e) {
            log.error("Неверный формат ключа шифрования (должен быть Base64): {}", e.getMessage());
            throw new EncryptionException("Неверный формат ключа шифрования", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String encrypt(String plainText) {
        log.debug("Шифрование данных, длина: {}", plainText != null ? plainText.length() : 0);

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] iv = cipher.getIV();
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + encrypted.length);
            byteBuffer.put(iv);
            byteBuffer.put(encrypted);
            String result = Base64.getEncoder().encodeToString(byteBuffer.array());
            log.debug("Шифрование успешно завершено");
            return result;
        } catch (Exception e) {
            log.error("Ошибка шифрования: {}", e.getMessage());
            throw new EncryptionException("Ошибка при шифровании данных", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String decrypt(String encryptedText) {
        log.debug("Дешифрование данных");

        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedText);
            ByteBuffer byteBuffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[GCM_IV_LENGTH];
            byteBuffer.get(iv);
            byte[] ciphertext = new byte[byteBuffer.remaining()];
            byteBuffer.get(ciphertext);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
            byte[] decrypted = cipher.doFinal(ciphertext);
            String result = new String(decrypted, StandardCharsets.UTF_8);
            log.debug("Дешифрование успешно завершено");
            return result;
        } catch (Exception e) {
            log.error("Ошибка дешифрования: {}", e.getMessage());
            throw new EncryptionException("Ошибка при дешифровании данных", e);
        }
    }

    @PostConstruct
    public void checkKey() {
        if (secretKey == null) {
            throw new IllegalStateException("Encryption key не задан");
        }
    }
}
