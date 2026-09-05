package com.fincore.cards.dto;

import com.fincore.cards.constants.CardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CardIssuanceRequest(
        @NotBlank(message = "Account number cannot be blank")
        String accountNumber,

        @NotNull(message = "Card type is required")
        CardType cardType
) {}
