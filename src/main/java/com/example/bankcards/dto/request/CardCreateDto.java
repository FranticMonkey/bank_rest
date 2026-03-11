package com.example.bankcards.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * DTO для создания новой банковской карты.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CardCreateDto {
    @NotBlank(message = "Номер карты обязателен")
    @Pattern(regexp = "\\d{16}", message = "Номер карты должен содержать 16 цифр")
    String cardNumber;

    @NotBlank(message = "Имя владельца обязательно")
    String ownerName;

    @NotBlank(message = "Срок действия обязателен")
    @Pattern(regexp = "(0[1-9]|1[0-2])/[0-9]{2}", message = "Срок действия должен быть в формате MM/YY")
    String expiryDate;

    @PositiveOrZero(message = "Начальный баланс не может быть отрицательным")
    BigDecimal initialBalance;
}
