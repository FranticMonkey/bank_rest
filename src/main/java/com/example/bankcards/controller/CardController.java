package com.example.bankcards.controller;

import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.dto.request.TransferDto;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/user/cards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Контроллер карт пользователя", description = "Операции с картами для обычных пользователей")
public class CardController {

    private final CardService cardService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("Аутентификация не найдена");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getId();
        }
        throw new IllegalStateException("User ID не найден");
    }

    @GetMapping
    @Operation(summary = "Получить список карт", description = "Постранично возвращает все карты текущего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список карт получен"),
            @ApiResponse(responseCode = "401", description = "Не авторизован")
    })
    public ResponseEntity<Page<CardDto>> getUserCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(cardService.getUserCards(userId, pageable));
    }

    @GetMapping("/{cardId}/balance")
    @Operation(summary = "Получить баланс карты", description = "Возвращает текущий баланс указанной карты")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Баланс получен"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён (карта не принадлежит пользователю)"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long cardId) {
        Long userId = getCurrentUserId();
        BigDecimal balance = cardService.getCardBalance(cardId, userId);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/{cardId}/block")
    @Operation(summary = "Заблокировать карту", description = "Запрашивает блокировку карты (только для владельца)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта заблокирована"),
            @ApiResponse(responseCode = "400", description = "Некорректный статус карты"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<String> blockCard(@PathVariable Long cardId) {
        Long userId = getCurrentUserId();
        cardService.blockCard(cardId, userId);
        return ResponseEntity.ok("Card blocked successfully");
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод между картами", description = "Выполняет перевод средств между картами пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Перевод выполнен"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещён"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferDto transferDto) {
        Long userId = getCurrentUserId();
        cardService.transfer(transferDto, userId);
        return ResponseEntity.ok("Transfer successful");
    }
}
