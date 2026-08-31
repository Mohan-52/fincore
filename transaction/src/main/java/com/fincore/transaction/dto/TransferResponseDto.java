package com.fincore.transaction.dto;

import com.fincore.transaction.constants.TransactionStatus;
import com.fincore.transaction.constants.TransactionType;

import java.time.LocalDateTime;

public record TransferResponseDto(
        String transactionReference,
        String sourceAccountNumber,
        String destinationAccountNumber,
        Long beneficiaryId,
        TransactionType transactionType,
        Long amount,
        String currency,
        TransactionStatus status,
        String description,
        LocalDateTime createdAt,
        LocalDateTime completedAt

){}
