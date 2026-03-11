package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UserCreateDto;
import com.example.bankcards.dto.request.UserUpdateDto;
import com.example.bankcards.dto.response.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.DuplicateResourceException;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    private final Long userId = 1L;

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getUserById_ShouldReturnUser_WhenExists() {
        User user = new User(userId, "test");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        User result = userService.getUserById(userId);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void getUserById_ShouldThrowEntityNotFoundException_WhenNotExists() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Пользователь с id 1 не найден");
    }

    @Test
    void createUser_ShouldReturnSavedUser_WhenUsernameUnique() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("name");
        dto.setPassword("password");
        dto.setEmail("test@mail.com");
        dto.setRole(Role.USER);

        when(userRepository.findByUsername("name")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.createUser(dto);

        assertThat(saved.getUsername()).isEqualTo("name");
        assertThat(saved.getPassword()).isEqualTo("encodedPass");
        assertThat(saved.getEmail()).isEqualTo("test@mail.com");
        assertThat(saved.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void createUser_ShouldThrowDuplicateResourceException_WhenUsernameExists() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("existing");
        when(userRepository.findByUsername("existing")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("уже существует");
    }

    @Test
    void updateUser_ShouldUpdateEmailAndPassword_WhenProvided() {
        User user = new User(userId, "name", "oldPass", "test@mail.com", Role.USER);
        UserUpdateDto dto = new UserUpdateDto();
        dto.setEmail("new@mail.com");
        dto.setPassword("newPass");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        userService.updateUser(userId, dto);

        assertThat(user.getEmail()).isEqualTo("new@mail.com");
        assertThat(user.getPassword()).isEqualTo("encodedNewPass");
        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_ShouldDisableUser() {
        User user = new User(userId, "name");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        userService.deleteUser(userId);

        verify(userRepository).delete(user);
        verify(userRepository, never()).save(any());
    }

    @Test
    void changeUserRole_ShouldUpdateRole() {
        User user = new User(userId, "name", "oldPass", "test@mail.com", Role.USER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        userService.changeUserRole(userId, Role.ADMIN);

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_ShouldThrowEntityNotFoundException_WhenUserNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Пользователь с id 1 не найден");

        verify(userRepository, never()).delete(any());
    }

    @Test
    void getAllUsers_ShouldReturnPageOfUserDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User(userId, "name", "oldPass", "test@mail.com", Role.USER);
        Page<User> page = new PageImpl<>(List.of(user), pageable, 1);
        when(userRepository.findAll(pageable)).thenReturn(page);

        Page<UserDto> result = userService.getAllUsers(pageable);

        assertThat(result).hasSize(1);
        UserDto dto = result.getContent().get(0);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getUsername()).isEqualTo("name");
        assertThat(dto.getEmail()).isEqualTo("test@mail.com");
        assertThat(dto.getRole()).isEqualTo(Role.USER);
    }
}
