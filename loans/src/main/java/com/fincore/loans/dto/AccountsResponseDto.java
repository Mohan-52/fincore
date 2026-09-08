package com.fincore.loans.dto;

import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.AccountType;

public record AccountsResponseDto(
        Long accountId,
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status,
        Long balance,
        String currency
) {}


