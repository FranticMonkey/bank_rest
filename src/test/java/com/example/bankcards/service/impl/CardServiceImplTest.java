package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.request.TransferDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.EncryptionService;
import com.example.bankcards.util.CardNumberMasker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private CardServiceImpl cardService;

    @Captor
    private ArgumentCaptor<Card> cardCaptor;

    private User testUser;
    private Card testCard;
    private final Long userId = 1L;
    private final Long cardId = 10L;

    @BeforeEach
    void setUp() {
        testUser = new User(userId, "testuser");

        testCard = new Card(
                cardId,
                "encryptedNumber",
                "John Doe",
                "12/25",
                CardStatus.ACTIVE,
                BigDecimal.valueOf(1000),
                testUser);
    }

    @Test
    void createCard_ShouldReturnCardDto_WhenValid() {
        CardCreateDto dto = new CardCreateDto();
        dto.setCardNumber("1234567890123456");
        dto.setOwnerName("John Doe");
        dto.setExpiryDate("12/25");
        dto.setInitialBalance(BigDecimal.valueOf(500));

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(encryptionService.encrypt(dto.getCardNumber())).thenReturn("encryptedNumber");
        when(encryptionService.decrypt("encryptedNumber")).thenReturn("1234567890123456");
        when(cardRepository.save(any(Card.class))).thenAnswer(inv -> {
            Card card = inv.getArgument(0);
            card.setId(1L);
            return card;
        });

        CardDto result = cardService.createCard(dto, userId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getMaskedNumber()).isEqualTo("**** **** **** 3456");
        assertThat(result.getOwnerName()).isEqualTo(dto.getOwnerName());
        assertThat(result.getExpiryDate()).isEqualTo(dto.getExpiryDate());
        assertThat(result.getStatus()).isEqualTo(CardStatus.ACTIVE);
        assertThat(result.getBalance()).isEqualByComparingTo("500");

        verify(cardRepository).save(cardCaptor.capture());
        Card savedCard = cardCaptor.getValue();
        assertThat(savedCard.getCardNumber()).isEqualTo("encryptedNumber");
        assertThat(savedCard.getUser()).isEqualTo(testUser);
    }

    @Test
    void createCard_ShouldThrowEntityNotFoundException_WhenUserNotFound() {
        CardCreateDto dto = new CardCreateDto();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.createCard(dto, userId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Пользователь с id " + userId + " не найден");
    }

    @Test
    void getUserCards_ShouldReturnPageOfCardDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Card> cards = List.of(testCard);
        Page<Card> page = new PageImpl<>(cards, pageable, cards.size());

        when(cardRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(encryptionService.decrypt(testCard.getCardNumber())).thenReturn("1234567890123456");

        Page<CardDto> result = cardService.getUserCards(userId, pageable);

        assertThat(result).hasSize(1);
        CardDto dto = result.getContent().getFirst();
        assertThat(dto.getMaskedNumber()).isEqualTo(CardNumberMasker.mask("1234567890123456"));
        assertThat(dto.getBalance()).isEqualTo(testCard.getBalance());
    }

    @Test
    void getCardBalance_ShouldReturnBalance_WhenCardBelongsToUser() {
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(testCard));

        BigDecimal balance = cardService.getCardBalance(cardId, userId);

        assertThat(balance).isEqualByComparingTo("1000");
    }

    @Test
    void getCardBalance_ShouldThrowAccessDenied_WhenCardNotBelong() {
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCardBalance(cardId, userId))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("не найдена или не принадлежит");
    }

    @Test
    void blockCard_ShouldSetStatusBlocked_WhenCardActive() {
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(testCard));

        cardService.blockCard(cardId, userId);

        assertThat(testCard.getStatus()).isEqualTo(CardStatus.BLOCKED);
        verify(cardRepository).save(testCard);
    }

    @Test
    void blockCard_ShouldThrowInvalidOperation_WhenAlreadyBlocked() {
        testCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(testCard));

        assertThatThrownBy(() -> cardService.blockCard(cardId, userId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("уже заблокирована");
    }

    @Test
    void transfer_ShouldTransferFunds_WhenValid() {
        Card fromCard = testCard;
        Card toCard = new Card(20L, "encrypted2", "John Doe", "12/25",
                CardStatus.ACTIVE, BigDecimal.valueOf(500), testUser);
        TransferDto transferDto = new TransferDto();
        transferDto.setFromCardId(cardId);
        transferDto.setToCardId(20L);
        transferDto.setAmount(BigDecimal.valueOf(200));

        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(20L, userId)).thenReturn(Optional.of(toCard));

        cardService.transfer(transferDto, userId);

        assertThat(fromCard.getBalance()).isEqualByComparingTo("800");
        assertThat(toCard.getBalance()).isEqualByComparingTo("700");
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transfer_ShouldThrowInsufficientFunds_WhenBalanceTooLow() {
        Card fromCard = testCard; // баланс 1000
        Card toCard = new Card(20L, "encrypted2", "John Doe", "12/25",
                CardStatus.ACTIVE, BigDecimal.valueOf(500), testUser);
        TransferDto transferDto = new TransferDto();
        transferDto.setFromCardId(cardId);
        transferDto.setToCardId(20L);
        transferDto.setAmount(BigDecimal.valueOf(1200));

        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(20L, userId)).thenReturn(Optional.of(toCard));

        assertThatThrownBy(() -> cardService.transfer(transferDto, userId))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessageContaining("Недостаточно средств");
    }

    @Test
    void transfer_ShouldThrowInvalidOperation_WhenSourceCardNotActive() {
        Card fromCard = testCard;
        fromCard.setStatus(CardStatus.BLOCKED);
        Card toCard = new Card(20L, "encrypted2", "John Doe", "12/25",
                CardStatus.ACTIVE, BigDecimal.valueOf(500), testUser);
        TransferDto transferDto = new TransferDto();
        transferDto.setFromCardId(cardId);
        transferDto.setToCardId(20L);
        transferDto.setAmount(BigDecimal.valueOf(200));

        when(cardRepository.findByIdAndUserId(cardId, userId)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(20L, userId)).thenReturn(Optional.of(toCard));

        assertThatThrownBy(() -> cardService.transfer(transferDto, userId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Карта отправителя не активна");
    }
}
