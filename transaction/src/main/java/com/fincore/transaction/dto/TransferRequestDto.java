package com.fincore.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransferRequestDto(
        @NotBlank
        String sourceAccountNumber,

        @NotNull
        Long beneficiaryId,

        @NotNull
        @Positive
        Long amount,

        @Size(max = 255)
        String description
) {}
