package com.fincore.cards.dto;


import com.fincore.cards.constants.AccountStatus;
import com.fincore.cards.constants.AccountType;

public record AccountsResponseDto(
        Long accountId,
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status,
        Long balance,
        String currency
) {}
