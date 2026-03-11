package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.request.UserCreateDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.dto.response.UserDto;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.AdminCardService;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Администратор", description = "Операции для администратора")
public class AdminController {

    private final AdminCardService adminCardService;
    private final CardService cardService;
    private final UserService userService;

    @GetMapping("/cards")
    @Operation(summary = "Получить все карты", description = "Возвращает все карты всех пользователей с пагинацией (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список карт получен"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён (недостаточно прав)")
    })
    public ResponseEntity<Page<CardDto>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(adminCardService.getAllCards(pageable));
    }

    @PostMapping("/cards")
    @Operation(summary = "Создать карту для пользователя", description = "Создаёт новую карту для указанного пользователя (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Карта создана"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<CardDto> createCardForUser(@Valid @RequestBody CardCreateDto dto,
                                                     @RequestParam Long userId) {
        CardDto created = adminCardService.createCardForUser(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/cards/{cardId}/status")
    @Operation(summary = "Изменить статус карты", description = "Изменяет статус карты (ACTIVE, BLOCKED, EXPIRED) – только для ADMIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус обновлён"),
            @ApiResponse(responseCode = "400", description = "Некорректный статус"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<String> changeCardStatus(@PathVariable Long cardId,
                                                   @RequestParam CardStatus status) {
        adminCardService.updateCardStatus(cardId, status);
        return ResponseEntity.ok("Status updated");
    }

    @DeleteMapping("/cards/{cardId}")
    @Operation(summary = "Удалить карту", description = "Полностью удаляет карту из базы данных (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Карта удалена"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<Void> deleteCard(@PathVariable Long cardId) {
        adminCardService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    @Operation(summary = "Получить всех пользователей")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список пользователей получен"),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён")
    })
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PostMapping("/users")
    @Operation(summary = "Создать нового пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Пользователь создан"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные"),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён")
    })  
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserCreateDto dto) {
        User user = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toUserDto(user));
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь найден"),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<UserDto> getUserById(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(toUserDto(user));
    }

    @PatchMapping("/users/{userId}/role")
    @Operation(summary = "Изменить роль пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Роль обновлена"),
        @ApiResponse(responseCode = "400", description = "Некорректная роль"),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<String> changeUserRole(@PathVariable Long userId,
                                                 @RequestParam Role role) {
        userService.changeUserRole(userId, role);
        return ResponseEntity.ok("Role updated");
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Удалить пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Пользователь удалён"),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    private UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
