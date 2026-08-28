package com.fincore.accounts.dto;

import com.fincore.accounts.constants.AccountStatus;
import jakarta.validation.constraints.NotBlank;

public record AccountStatusDto(
        @NotBlank(message = "accounts status cannot be null")
        AccountStatus accountStatus
) {
}
