package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Сервис для административных операций с картами.
 * Доступен только пользователям с ролью ADMIN.
 */
public interface AdminCardService {

    /**
     * Получить все карты всех пользователей с пагинацией.
     *
     * @param pageable параметры пагинации
     * @return страница DTO карт
     */
    Page<CardDto> getAllCards(Pageable pageable);

    /**
     * Изменить статус карты.
     *
     * @param cardId    идентификатор карты
     * @param newStatus новый статус
     */
    void updateCardStatus(Long cardId, CardStatus newStatus);

    /**
     * Полностью удалить карту из базы данных.
     *
     * @param cardId идентификатор карты
     */
    void deleteCard(Long cardId);

    /**
     * Создать карту для любого пользователя.
     *
     * @param dto    данные карты
     * @param userId идентификатор пользователя-владельца
     * @return DTO созданной карты
     */
    CardDto createCardForUser(CardCreateDto dto, Long userId);

    /**
     * Получить все карты конкретного пользователя.
     *
     * @param userId   идентификатор пользователя
     * @param pageable параметры пагинации
     * @return страница DTO карт
     */
    Page<CardDto> getCardsByUserId(Long userId, Pageable pageable);
}