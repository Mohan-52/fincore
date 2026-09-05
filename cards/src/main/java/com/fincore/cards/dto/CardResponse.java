package com.fincore.cards.dto;

import com.fincore.cards.constants.CardStatus;
import com.fincore.cards.constants.CardType;

import java.time.LocalDate;

public record CardResponse(
        Long cardId,
        String maskedCardNumber,
        Long customerId,
        CardType cardType,
        CardStatus status,
        LocalDate expiryDate,
        Long dailyLimit,
        boolean atmEnabled,
        boolean onlineEnabled,
        boolean internationalEnabled
) {}
