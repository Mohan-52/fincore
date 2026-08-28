package com.fincore.accounts.dto;

import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.constants.AccountType;

public record AccountsResponseDto(
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status,
        Long balance,
        String currency
) {}
