package com.example.bankcards.service;

import com.example.bankcards.dto.request.LoginRequest;
import com.example.bankcards.dto.request.RegisterRequest;
import com.example.bankcards.dto.response.JwtResponse;
import com.example.bankcards.entity.User;

/**
 * Сервис для операций аутентификации и регистрации.
 */
public interface AuthService {

    /**
     * Аутентифицирует пользователя и возвращает JWT токен.
     *
     * @param request данные для входа (username, password)
     * @return JwtResponse с токеном
     */
    JwtResponse authenticate(LoginRequest request);

    /**
     * Регистрирует нового пользователя с ролью USER.
     *
     * @param request данные регистрации
     * @return зарегистрированный пользователь
     */
    User register(RegisterRequest request);
}
