package com.fincore.accounts.dto;

import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.constants.AccountType;

public record AccountsResponseDto(
        Long accountId,
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status,
        Long balance,
        String currency
) {}


