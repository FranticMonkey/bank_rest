package com.example.bankcards.dto.response;

import com.example.bankcards.entity.CardStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * DTO для отображения информации о карте.
 * Номер карты возвращается в замаскированном виде.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CardDto {
    Long id;
    String maskedNumber;
    String ownerName;
    String expiryDate;
    CardStatus status;
    BigDecimal balance;
}