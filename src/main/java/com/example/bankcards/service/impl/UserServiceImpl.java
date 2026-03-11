package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UserCreateDto;
import com.example.bankcards.dto.request.UserUpdateDto;
import com.example.bankcards.dto.response.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.DuplicateResourceException;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Реализация сервиса управления пользователями.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Пользователь с id %d не найден", userId)
                ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Пользователь с username '%s' не найден", username)
                ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public User createUser(UserCreateDto dto) {
        log.info("Создание нового пользователя: {}", dto.getUsername());

        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new DuplicateResourceException(
                    String.format("Пользователь с именем '%s' уже существует", dto.getUsername())
            );
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setRole(dto.getRole() != null ? dto.getRole() : Role.USER);

        User saved = userRepository.save(user);
        log.info("Пользователь создан с id: {}", saved.getId());
        return saved;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public User updateUser(Long userId, UserUpdateDto dto) {
        log.info("Обновление пользователя по id: {}", userId);
        User user = getUserById(userId);

        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
            log.debug("Обновлён email пользователя id {}: {}", userId, dto.getEmail());
        }
        if (dto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            log.debug("Обновлён пароль пользователя id {}", userId);
        }

        return userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteUser(Long userId) {
        log.info("Удаление пользователя по id: {}", userId);
        User user = getUserById(userId);
        userRepository.delete(user);
        log.info("Пользователь id {} удалён", userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void changeUserRole(Long userId, Role newRole) {
        log.info("Изменение роли пользователя по id: {} на {}", userId, newRole);
        User user = getUserById(userId);
        user.setRole(newRole);
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        log.debug("Запрос списка всех пользователей");
        return userRepository.findAll(pageable)
                .map(this::toDto);
    }

    /**
     * Преобразование сущности User в UserDto.
     *
     * @param user сущность
     * @return DTO
     */
    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}