package com.example.bankcards.service.impl;

import com.example.bankcards.exception.EncryptionException;
import com.example.bankcards.service.impl.EncryptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncryptionServiceImplTest {

    private EncryptionServiceImpl encryptionService;

    @BeforeEach
    void setUp() {
        String base64Key = Base64.getEncoder().encodeToString(new byte[32]);
        encryptionService = new EncryptionServiceImpl(base64Key);
    }

    @Test
    void encryptAndDecrypt_ShouldReturnOriginalString() {
        String original = "1234567890123456";

        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertThat(decrypted).isEqualTo(original);
        assertThat(encrypted).isNotEqualTo(original);
    }

    @Test
    void decrypt_ShouldThrowException_WhenDataCorrupted() {
        String invalidData = "invalid_base64";

        assertThatThrownBy(() -> encryptionService.decrypt(invalidData))
                .isInstanceOf(EncryptionException.class)
                .hasMessageContaining("Ошибка при дешифровании");
    }
}
