package com.example.bankcards.dto.response;

import com.example.bankcards.entity.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

/**
 * DTO для отображения информации о пользователе.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDto {
    Long id;
    String username;
    String email;
    Role role;
}
