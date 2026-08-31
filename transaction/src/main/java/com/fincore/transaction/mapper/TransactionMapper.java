package com.fincore.transaction.mapper;

import com.fincore.transaction.dto.DepositResponseDto;
import com.fincore.transaction.dto.TransactionDto;
import com.fincore.transaction.dto.TransferResponseDto;
import com.fincore.transaction.dto.WithdrawalResponseDto;
import com.fincore.transaction.entity.Transaction;

public class TransactionMapper {
    public static TransferResponseDto mapToTransferResponseDto(Transaction transaction, String sourceAccNum, String destinationAccNum){
        return  new TransferResponseDto(
                transaction.getTransactionReference(),
                sourceAccNum,
                destinationAccNum,
                transaction.getBeneficiaryId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()
        );
    }

    public static DepositResponseDto mapTODepositResponseDto(Transaction transaction, String accountNumber){
        return new DepositResponseDto(
                transaction.getTransactionReference(),
                accountNumber,
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()

        );
    }

    public static WithdrawalResponseDto mapTOWithDrawResponseDto(Transaction transaction, String accountNumber){
        return new WithdrawalResponseDto(
                transaction.getTransactionReference(),
                accountNumber,
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()
        );
    }

    public static TransactionDto mapToTransactionDto(Transaction transaction){
        return new TransactionDto(
                transaction.getTransactionReference(),
                transaction.getSourceAccountId(),
                transaction.getDestinationAccountId(),
                transaction.getBeneficiaryId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getCompletedAt()
        );
    }
}
