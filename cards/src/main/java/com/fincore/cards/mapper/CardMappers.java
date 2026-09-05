package com.fincore.cards.mapper;

import com.fincore.cards.dto.CardResponse;
import com.fincore.cards.entity.Card;

public class CardMappers {
    public static CardResponse mapToDto(Card card){
        return new CardResponse(
                card.getId(),
                card.getCardNumber(),
                card.getCustomerId(),
                card.getCardType(),
                card.getStatus(),
                card.getExpiryDate(),
                card.getDailyLimit(),
                card.isAtmEnabled(),
                card.isOnlineEnabled(),
                card.isInternationalEnabled()
        );
    }
}
