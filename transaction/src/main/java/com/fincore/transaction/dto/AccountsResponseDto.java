package com.fincore.transaction.dto;

import com.fincore.transaction.constants.AccountStatus;
import com.fincore.transaction.constants.AccountType;

public record AccountsResponseDto(
        Long accountId,
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status,
        Long balance,
        String currency
) {}
