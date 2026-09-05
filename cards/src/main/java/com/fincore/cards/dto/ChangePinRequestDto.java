package com.fincore.cards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePinRequestDto(
        @NotBlank
        String cardNumber,

        @Pattern(regexp = "^[0-9]{4}")
        String oldPin,

        @Pattern(regexp = "^[0-9]{4}")
        String newPin
) {
}
