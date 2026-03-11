package com.example.bankcards.service;

import com.example.bankcards.dto.request.UserCreateDto;
import com.example.bankcards.dto.request.UserUpdateDto;
import com.example.bankcards.dto.response.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Сервис для управления пользователями.
 * Предоставляет операции создания, обновления, удаления и получения пользователей.
 */
public interface UserService {

    /**
     * Получить пользователя по идентификатору.
     *
     * @param userId идентификатор пользователя
     * @return сущность пользователя
     * @throws com.example.bankcards.exception.EntityNotFoundException если пользователь не найден
     */
    User getUserById(Long userId);

    /**
     * Получить пользователя по имени пользователя.
     *
     * @param username имя пользователя
     * @return сущность пользователя
     * @throws com.example.bankcards.exception.EntityNotFoundException если пользователь не найден
     */
    User getUserByUsername(String username);

    /**
     * Создать нового пользователя.
     *
     * @param dto данные для создания пользователя
     * @return созданный пользователь
     * @throws com.example.bankcards.exception.DuplicateResourceException если пользователь с таким username уже существует
     */
    User createUser(UserCreateDto dto);

    /**
     * Обновить данные пользователя.
     *
     * @param userId идентификатор пользователя
     * @param dto    данные для обновления
     * @return обновлённый пользователь
     */
    User updateUser(Long userId, UserUpdateDto dto);

    /**
     * Удаление пользователя.
     *
     * @param userId идентификатор пользователя
     */
    void deleteUser(Long userId);

    /**
     * Изменить роль пользователя.
     *
     * @param userId  идентификатор пользователя
     * @param newRole новая роль
     */
    void changeUserRole(Long userId, Role newRole);

    /**
     * Получить всех пользователей с пагинацией.
     *
     * @param pageable параметры пагинации
     * @return страница DTO пользователей
     */
    Page<UserDto> getAllUsers(Pageable pageable);
}
