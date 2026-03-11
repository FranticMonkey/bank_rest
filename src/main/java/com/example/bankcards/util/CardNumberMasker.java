package com.example.bankcards.util;

import lombok.experimental.UtilityClass;

/**
 * Утилитный класс для маскирования номеров банковских карт.
 * Формат маски: "**** **** **** 1234" (отображаются только последние 4 цифры).
 */
@UtilityClass
public class CardNumberMasker {

    /**
     * Маскирует полный номер карты.
     *
     * @param plainCardNumber полный номер карты (незашифрованный, только цифры)
     * @return замаскированный номер или исходную строку, если длина меньше 4
     */
    public static String mask(String plainCardNumber) {
        if (plainCardNumber == null || plainCardNumber.length() < 4) {
            return plainCardNumber;
        }
        String last4 = plainCardNumber.substring(plainCardNumber.length() - 4);
        return "**** **** **** " + last4;
    }
}
