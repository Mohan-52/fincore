package com.fincore.accounts.dto;

import com.fincore.accounts.constants.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateAccountRequestDto(
        @NotBlank
        Long customerId,
        @NotBlank
        AccountType accountType,
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency
) {}
