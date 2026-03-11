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
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.EncryptionService;
import com.example.bankcards.util.CardNumberMasker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Реализация сервиса операций с картами для обычных пользователей.
 * Содержит логику создания карт, просмотра, блокировки и переводов.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    /**
     * {@inheritDoc}
     */
    @Override
    public CardDto createCard(CardCreateDto dto, Long userId) {
        log.info("Создание новой карты для пользователя с id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Пользователь с id %d не найден", userId)
                ));

        String encryptedNumber = encryptionService.encrypt(dto.getCardNumber());

        Card card = new Card();
        card.setCardNumber(encryptedNumber);
        card.setOwnerName(dto.getOwnerName());
        card.setExpiryDate(dto.getExpiryDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(dto.getInitialBalance() != null ? dto.getInitialBalance() : BigDecimal.ZERO);
        card.setUser(user);

        Card savedCard = cardRepository.save(card);
        log.info("Карта успешно создана, id: {}", savedCard.getId());

        return toDto(savedCard);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getUserCards(Long userId, Pageable pageable) {
        log.debug("Запрос списка карт для пользователя id: {}", userId);
        return cardRepository.findByUserId(userId, pageable)
                .map(this::toDto);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCardBalance(Long cardId, Long userId) {
        Card card = getCardByIdAndUser(cardId, userId);
        return card.getBalance();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void blockCard(Long cardId, Long userId) {
        Card card = getCardByIdAndUser(cardId, userId);

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new IllegalStateException("Карта уже заблокирована");
        }
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new IllegalStateException("Нельзя заблокировать карту с истекшим сроком действия");
        }

        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
        log.info("Карта id: {} заблокирована пользователем id: {}", cardId, userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void transfer(TransferDto transferDto, Long userId) {
        log.info("Запрос перевода от пользователя id: {}", userId);

        Card fromCard = getCardByIdAndUser(transferDto.getFromCardId(), userId);
        Card toCard = getCardByIdAndUser(transferDto.getToCardId(), userId);

        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Карта отправителя не активна");
        }
        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Карта получателя не активна");
        }

        BigDecimal amount = transferDto.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    String.format("Недостаточно средств на карте. Доступно: %s, запрошено: %s",
                            fromCard.getBalance(), amount)
            );
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        log.info("Перевод выполнен успешно. С карты {} на карту {}, сумма: {}",
                fromCard.getId(), toCard.getId(), amount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Card getCardByIdAndUser(Long cardId, Long userId) {
        return cardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new AccessDeniedException(
                        String.format("Карта с id %d не найдена или не принадлежит пользователю id %d", cardId, userId)
                ));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CardDto toDto(Card card) {
        String plainNumber = encryptionService.decrypt(card.getCardNumber());
        String maskedNumber = CardNumberMasker.mask(plainNumber);

        return CardDto.builder()
                .id(card.getId())
                .maskedNumber(maskedNumber)
                .ownerName(card.getOwnerName())
                .expiryDate(card.getExpiryDate())
                .status(card.getStatus())
                .balance(card.getBalance())
                .build();
    }
}