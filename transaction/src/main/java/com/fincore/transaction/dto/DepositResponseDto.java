package com.fincore.transaction.dto;

import com.fincore.transaction.constants.TransactionStatus;

import java.time.LocalDateTime;

public record DepositResponseDto(
        String transactionReference,
        String accountNumber,
        Long amount,
        String currency,
        TransactionStatus status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {}
