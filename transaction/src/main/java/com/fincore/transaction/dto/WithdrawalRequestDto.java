package com.fincore.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record WithdrawalRequestDto(
        @NotBlank
        String accountNumber,

        @NotNull
        @Positive
        Long amount,

        @Size(max = 255)
        String description
) {}
