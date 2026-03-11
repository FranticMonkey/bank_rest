package com.example.bankcards;

import com.example.bankcards.util.CardNumberMasker;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CardNumberMaskerTest {

    @Test
    void mask_ShouldReturnMaskedNumber_WhenNumberIs16Digits() {
        String plainNumber = "1234567890123456";

        String masked = CardNumberMasker.mask(plainNumber);

        assertThat(masked).isEqualTo("**** **** **** 3456");
    }

    @Test
    void mask_ShouldReturnOriginal_WhenNumberIsLessThan4Digits() {
        String shortNumber = "123";

        String masked = CardNumberMasker.mask(shortNumber);

        assertThat(masked).isEqualTo("123");
    }

    @Test
    void mask_ShouldReturnNull_WhenInputIsNull() {
        String masked = CardNumberMasker.mask(null);

        assertThat(masked).isNull();
    }

    @Test
    void mask_ShouldHandleNumberWithSpaces_ButLast4Works() {
        String numberWithSpaces = "1234 5678 9012 3456";
        String masked = CardNumberMasker.mask(numberWithSpaces);

        assertThat(masked).isEqualTo("**** **** **** 3456");
    }
}
