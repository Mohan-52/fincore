package com.fincore.transaction.dto;

import com.fincore.transaction.constants.TransactionStatus;
import com.fincore.transaction.constants.TransactionType;

import java.time.LocalDateTime;

public record TransactionDto(
        String transactionReference,
        Long sourceAccountId,
        Long destinationAccountId,
        Long beneficiaryId,
        TransactionType transactionType,
        Long amount,
        String currency,
        TransactionStatus status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {}
