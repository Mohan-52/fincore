package com.fincore.cards.service.impl;

import com.fincore.cards.client.AccountsClient;
import com.fincore.cards.constants.AccountStatus;
import com.fincore.cards.constants.CardStatus;
import com.fincore.cards.constants.CustomerStatus;
import com.fincore.cards.dto.*;
import com.fincore.cards.entity.Card;
import com.fincore.cards.exception.InvalidStateException;
import com.fincore.cards.exception.ResourceAllReadyExistsException;
import com.fincore.cards.exception.ResourceNotFoundException;
import com.fincore.cards.mapper.CardMappers;
import com.fincore.cards.repository.CardRepository;
import com.fincore.cards.service.ICardsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements ICardsService {

    private final PinEncoder pinEncoder;
    private final CardRepository cardsRepository;
    private final AccountsClient accountsClient;
    private final CardNumberGeneratorImpl cardNumberGenerator;

    @Override
    public CardResponse issueCard(CardIssuanceRequest request) {

        AccountDetailsDto accountDetails =
                accountsClient.getAccountDetails(request.accountNumber());

        AccountsResponseDto account = accountDetails.account();
        CustomerDto customer = accountDetails.customer();

        if (account.status() != AccountStatus.ACTIVE) {
            throw new ResourceAllReadyExistsException(
                    "Account is not active"
            );
        }

        if (customer.status() != CustomerStatus.ACTIVE) {
            throw new ResourceAllReadyExistsException(
                    "Customer is not active"
            );
        }

        if (cardsRepository.existsByAccountIdAndCardType(
                account.accountId(),
                request.cardType())) {

            throw new ResourceAllReadyExistsException(
                    "A " + request.cardType().name().toLowerCase()
                            + " card already exists for this account"
            );
        }

        String cardNumber = cardNumberGenerator.generate();

        LocalDate expiryDate = LocalDate.now().plusYears(5);

        Card card = Card.builder()
                .cardNumber(cardNumber)
                .customerId(customer.customerId())
                .accountId(account.accountId())
                .cardType(request.cardType())
                .status(CardStatus.PENDING)
                .expiryDate(expiryDate)
                .dailyLimit(50000L)
                .atmEnabled(true)
                .onlineEnabled(true)
                .internationalEnabled(false)
                .build();

        Card savedCard = cardsRepository.save(card);

        return CardMappers.mapToDto(savedCard);
    }

    @Override
    public void activateCard(String cardNumber) {

        Card card = cardsRepository.findByCardNumber(cardNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Card not found")
                );

        if (card.getStatus() != CardStatus.PENDING) {
            throw new InvalidStateException(
                    "Only pending cards can be activated"
            );
        }

        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            throw new InvalidStateException(
                    "Cannot activate an expired card"
            );
        }

        AccountsResponseDto account=accountsClient.getAccount(card.getAccountId());

        if(account.status()!=AccountStatus.ACTIVE){
            throw new InvalidStateException("Account is inactive");
        }

        card.setStatus(CardStatus.ACTIVE);

        cardsRepository.save(card);
    }

    @Override
    public CardResponse getCardDetails(String cardNumber) {
        return CardMappers.mapToDto(cardsRepository.findByCardNumber(cardNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Card not found with")));
    }

    @Override
    public CardResponse getCardDetailsByCustomer(Long customerId) {
        return CardMappers.mapToDto(cardsRepository.findByCustomerId(customerId)
                .orElseThrow(()-> new ResourceNotFoundException("Card not found with")));
    }

    @Override
    public CardResponse updateCardStatus(
            CardStatus requested,
            String cardNumber) {

        Card card = cardsRepository.findByCardNumber(cardNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Card not found")
                );

        validateStatusChange(
                card.getStatus(),
                requested
        );

        card.setStatus(requested);

        Card savedCard = cardsRepository.save(card);

        return CardMappers.mapToDto(savedCard);
    }

    @Override
    public void setPin(SetPinRequestDto request) {

        Card card = cardsRepository.findByCardNumber(request.cardNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Card not found")
                );

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new InvalidStateException(
                    "You can only set PIN for active cards"
            );
        }

        if (card.getPinHash() != null) {
            throw new InvalidStateException(
                    "PIN is already set. Please use change PIN option"
            );
        }

        card.setPinHash(
                pinEncoder.encode(request.pin())
        );

        cardsRepository.save(card);
    }

    @Override
    public void changePin(ChangePinRequestDto request) {

        Card card = cardsRepository.findByCardNumber(request.cardNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Card not found")
                );

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new InvalidStateException(
                    "You can only change PIN for active cards"
            );
        }

        if (card.getPinHash() == null) {
            throw new InvalidStateException(
                    "PIN has not been set. Please use set PIN option"
            );
        }

        if (!pinEncoder.matches(
                request.oldPin(),
                card.getPinHash())) {

            throw new InvalidStateException(
                    "Incorrect PIN"
            );
        }

        card.setPinHash(
                pinEncoder.encode(request.newPin())
        );

        cardsRepository.save(card);
    }


    private void validateStatusChange(
            CardStatus current,
            CardStatus requested) {

        if (current == requested) {
            throw new InvalidStateException(
                    "Card is already in " + current + " state"
            );
        }

        if (current == CardStatus.EXPIRED) {
            throw new InvalidStateException(
                    "Expired cards cannot change status"
            );
        }

        if (current == CardStatus.BLOCKED) {
            throw new InvalidStateException(
                    "Blocked cards cannot change status"
            );
        }

        if (requested == CardStatus.PENDING) {
            throw new InvalidStateException(
                    "Card cannot be moved to PENDING state"
            );
        }

        switch (current) {

            case PENDING -> {
                if (requested != CardStatus.ACTIVE) {
                    throw new InvalidStateException(
                            "Pending card can only be activated"
                    );
                }
            }

            case ACTIVE -> {
                if (requested != CardStatus.TEMPORARILY_FROZEN
                        && requested != CardStatus.BLOCKED) {

                    throw new InvalidStateException(
                            "Active card can only be frozen or blocked"
                    );
                }
            }

            case TEMPORARILY_FROZEN -> {
                if (requested != CardStatus.ACTIVE
                        && requested != CardStatus.BLOCKED) {

                    throw new InvalidStateException(
                            "Frozen card can only be activated or blocked"
                    );
                }
            }
        }
    }
}
