package com.example.bankcards.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * DTO для обновления данных пользователя.
 */
@Data
public class UserUpdateDto {
    @Email(message = "Некорректный формат email")
    private String email;
    private String password;
}