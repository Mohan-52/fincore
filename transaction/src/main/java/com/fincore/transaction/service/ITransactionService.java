package com.fincore.transaction.service;

import com.fincore.transaction.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ITransactionService {
    TransferResponseDto initiateTransfer(
            TransferRequestDto request,
            String idempotencyKey
    );

    DepositResponseDto deposit(
            DepositRequestDto request,
            String idempotencyKey
    );

    WithdrawalResponseDto withdraw(
            WithdrawalRequestDto request,
            String idempotencyKey
    );

    TransactionDto getTransaction(
            String transactionReference
    );

    Page<TransactionDto> getTransactionHistory(
            String accountNumber,
            Pageable pageable
    );
}
