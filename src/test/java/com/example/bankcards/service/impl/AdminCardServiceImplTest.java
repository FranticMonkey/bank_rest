package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCardServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardService cardService;

    @InjectMocks
    private AdminCardServiceImpl adminCardService;

    private final Long userId = 1L;
    private final Long cardId = 10L;

    @Test
    void getAllCards_ShouldReturnPageOfCardDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Card card = new Card();
        Page<Card> page = new PageImpl<>(List.of(card), pageable, 1);
        CardDto dto = new CardDto();

        when(cardRepository.findAll(pageable)).thenReturn(page);
        when(cardService.toDto(card)).thenReturn(dto);

        Page<CardDto> result = adminCardService.getAllCards(pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(dto);
    }

    @Test
    void updateCardStatus_ShouldChangeStatus_WhenCardExists() {
        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        adminCardService.updateCardStatus(cardId, CardStatus.BLOCKED);

        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
        verify(cardRepository).save(card);
    }

    @Test
    void updateCardStatus_ShouldThrowEntityNotFoundException_WhenCardNotFound() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminCardService.updateCardStatus(cardId, CardStatus.BLOCKED))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Карта с id " + cardId + " не найдена");
    }

    @Test
    void deleteCard_ShouldDeleteCard_WhenExists() {
        when(cardRepository.existsById(cardId)).thenReturn(true);

        adminCardService.deleteCard(cardId);

        verify(cardRepository).deleteById(cardId);
    }

    @Test
    void deleteCard_ShouldThrowEntityNotFoundException_WhenCardNotFound() {
        when(cardRepository.existsById(cardId)).thenReturn(false);

        assertThatThrownBy(() -> adminCardService.deleteCard(cardId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Карта с id " + cardId + " не найдена");
    }

    @Test
    void createCardForUser_ShouldDelegateToCardService_WhenUserExists() {
        CardCreateDto dto = new CardCreateDto();
        dto.setCardNumber("1234567890123456");
        dto.setOwnerName("John");
        dto.setExpiryDate("12/25");
        dto.setInitialBalance(BigDecimal.valueOf(100));
        CardDto expectedDto = new CardDto();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(cardService.createCard(dto, userId)).thenReturn(expectedDto);

        CardDto result = adminCardService.createCardForUser(dto, userId);

        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    void createCardForUser_ShouldThrowEntityNotFoundException_WhenUserNotFound() {
        CardCreateDto dto = new CardCreateDto();
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> adminCardService.createCardForUser(dto, userId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Пользователь с id " + userId + " не найден");
    }

    @Test
    void getCardsByUserId_ShouldReturnPageOfCardDtos_WhenUserExists() {
        Pageable pageable = PageRequest.of(0, 10);
        Card card = new Card();
        Page<Card> page = new PageImpl<>(List.of(card), pageable, 1);
        CardDto dto = new CardDto();

        when(userRepository.existsById(userId)).thenReturn(true);
        when(cardRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(cardService.toDto(card)).thenReturn(dto);

        Page<CardDto> result = adminCardService.getCardsByUserId(userId, pageable);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(dto);
    }

    @Test
    void getCardsByUserId_ShouldThrowEntityNotFoundException_WhenUserNotFound() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> adminCardService.getCardsByUserId(userId, pageable))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Пользователь с id " + userId + " не найден");
    }
}
