package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.AdminCardService;
import com.example.bankcards.service.CardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Реализация административного сервиса для карт.
 * Использует CardRepository напрямую и делегирует часть операций CardService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AdminCardServiceImpl implements AdminCardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardService cardService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getAllCards(Pageable pageable) {
        log.debug("Администратор запрашивает все карты");
        return cardRepository.findAll(pageable)
                .map(cardService::toDto);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateCardStatus(Long cardId, CardStatus newStatus) {
        log.info("Администратор изменяет статус карты id: {} на {}", cardId, newStatus);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Карта с id %d не найдена", cardId)
                ));

        card.setStatus(newStatus);
        cardRepository.save(card);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteCard(Long cardId) {
        log.info("Администратор удаляет карту id: {}", cardId);

        if (!cardRepository.existsById(cardId)) {
            throw new EntityNotFoundException(String.format("Карта с id %d не найдена", cardId));
        }

        cardRepository.deleteById(cardId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CardDto createCardForUser(CardCreateDto dto, Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException(String.format("Пользователь с id %d не найден", userId));
        }

        return cardService.createCard(dto, userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getCardsByUserId(Long userId, Pageable pageable) {
        log.debug("Администратор запрашивает карты пользователя id: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException(String.format("Пользователь с id %d не найден", userId));
        }

        return cardRepository.findByUserId(userId, pageable)
                .map(cardService::toDto);
    }
}