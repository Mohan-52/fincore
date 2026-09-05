package com.fincore.cards.service;

import com.fincore.cards.constants.CardStatus;
import com.fincore.cards.dto.CardIssuanceRequest;
import com.fincore.cards.dto.CardResponse;
import com.fincore.cards.dto.ChangePinRequestDto;
import com.fincore.cards.dto.SetPinRequestDto;

public interface ICardsService {
    CardResponse issueCard(CardIssuanceRequest request);
    void activateCard(String cardNumber);
    CardResponse getCardDetails(String cardNumber);
    CardResponse getCardDetailsByCustomer(Long customerId);
    CardResponse updateCardStatus(CardStatus status, String cardNumber);
    void setPin(SetPinRequestDto request);
    void changePin(ChangePinRequestDto request);
}
