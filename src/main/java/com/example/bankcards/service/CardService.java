package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardCreateDto;
import com.example.bankcards.dto.request.TransferDto;
import com.example.bankcards.dto.response.CardDto;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Сервис для операций с картами, доступных пользователю.
 */
public interface CardService {
    /**
     * Создать новую карту для указанного пользователя.
     * @param dto данные карты (номер, владелец, срок, начальный баланс)
     * @param userId идентификатор владельца
     * @return созданная карта (DTO с маскированным номером)
     */
    CardDto createCard(CardCreateDto dto, Long userId);

    /**
     * Возвращает все карты пользователя с пагинацией.
     *
     * @param userId   идентификатор пользователя
     * @param pageable параметры пагинации
     * @return страница DTO карт с маскированными номерами
     */
    Page<CardDto> getUserCards(Long userId, Pageable pageable);

    /**
     * Получает баланс карты.
     *
     * @param cardId идентификатор карты
     * @param userId идентификатор владельца (для проверки доступа)
     * @return текущий баланс
     */
    BigDecimal getCardBalance(Long cardId, Long userId);

    /**
     * Блокирует карту по запросу пользователя.
     *
     * @param cardId идентификатор карты
     * @param userId идентификатор владельца
     */
    void blockCard(Long cardId, Long userId);

    /**
     * Выполняет перевод средств между картами одного пользователя.
     *
     * @param transferDto данные перевода (откуда, куда, сумма)
     * @param userId      идентификатор владельца
     */
    void transfer(TransferDto transferDto, Long userId);

    /**
     * Находит карту по ID и проверяет принадлежность пользователю.
     *
     * @param cardId идентификатор карты
     * @param userId идентификатор пользователя
     * @return сущность карты
     */
    Card getCardByIdAndUser(Long cardId, Long userId);

    /**
     * Преобразует сущность Card в DTO с маскировкой номера.
     *
     * @param card сущность карты
     * @return DTO
     */
    CardDto toDto(Card card);
}
