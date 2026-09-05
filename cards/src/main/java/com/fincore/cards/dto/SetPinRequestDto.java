package com.fincore.cards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SetPinRequestDto(
        @Pattern(regexp = "^[0-9]{4}")
        String pin,
        @NotBlank
        String cardNumber) {
}
