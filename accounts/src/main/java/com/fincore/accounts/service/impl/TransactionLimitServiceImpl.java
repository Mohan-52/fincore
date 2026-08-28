package com.fincore.accounts.service.impl;

import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.dto.AccountLimit;
import com.fincore.accounts.dto.FinCoreTransactionLimits;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.TransactionLimit;
import com.fincore.accounts.exception.InvalidOperationException;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.TransactionLimitMapper;
import com.fincore.accounts.repository.AccountsRepository;
import com.fincore.accounts.repository.TransactionLimitRepository;
import com.fincore.accounts.service.ITransactionLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionLimitServiceImpl implements ITransactionLimitService {

    private final FinCoreTransactionLimits finCoreTransactionLimits;
    private final TransactionLimitRepository transactionLimitRepository;
    private final AccountsRepository accountsRepository;

    @Override
    public AccountLimit getLimits(String accountNumber) {
        Accounts account=accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Account","account number",accountNumber));
        TransactionLimit transactionLimit=transactionLimitRepository.findByAccountId(account.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Transaction limit", "account id",account.getId().toString()));
        return TransactionLimitMapper.mapToDto(transactionLimit);
    }

    @Override
    public TransactionLimit createDefaultLimits(Accounts accounts) {

        AccountLimit accountLimit=switch (accounts.getAccountType()){
            case SAVINGS -> finCoreTransactionLimits.savings();
            case CURRENT -> finCoreTransactionLimits.current();
        };

        TransactionLimit transactionLimit=new TransactionLimit();
        transactionLimit.setAccountId(accounts.getId());
        transactionLimit.setPerTransactionLimit(accountLimit.perTransaction());
        transactionLimit.setDailyWithdrawalLimit(accountLimit.dailyWithdrawal());
        transactionLimit.setDailyDepositLimit(accountLimit.dailyDeposit());
        transactionLimit.setDailyTransferLimit(accountLimit.dailyTransfer());

         return transactionLimitRepository.save(transactionLimit);
    }

    @Override
    public AccountLimit updateLimits(String accountNumber, AccountLimit request) {
        Accounts account=accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Account","account number",accountNumber));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidOperationException(
                    "Transaction limits can only be updated for an active account"
            );
        }

        TransactionLimit transactionLimit=transactionLimitRepository.findByAccountId(account.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Transaction limit", "account id",account.getId().toString()));

        validateLimits(account, request);

        transactionLimit.setDailyTransferLimit(request.dailyTransfer());
        transactionLimit.setPerTransactionLimit(request.perTransaction());
        transactionLimit.setDailyWithdrawalLimit(request.dailyWithdrawal());
        transactionLimit.setDailyDepositLimit(request.dailyDeposit());
        return TransactionLimitMapper.mapToDto(transactionLimitRepository.save(transactionLimit));
    }

    private void validateLimits(
            Accounts account,
            AccountLimit request) {

        AccountLimit bankLimit = switch (account.getAccountType()) {
            case SAVINGS -> finCoreTransactionLimits.savings();
            case CURRENT -> finCoreTransactionLimits.current();
        };

        if (request.dailyTransfer() < 0
                || request.perTransaction() < 0
                || request.dailyWithdrawal() < 0
                || request.dailyDeposit() < 0) {

            throw new InvalidOperationException(
                    "Transaction limits cannot be negative"
            );
        }

        if (request.dailyTransfer() > bankLimit.dailyTransfer()
                || request.perTransaction() > bankLimit.perTransaction()
                || request.dailyWithdrawal() > bankLimit.dailyWithdrawal()
                || request.dailyDeposit() > bankLimit.dailyDeposit()) {

            throw new InvalidOperationException(
                    "Transaction limit cannot exceed bank limit"
            );
        }

        if (request.perTransaction()
                > request.dailyTransfer()) {

            throw new InvalidOperationException(
                    "Per transaction limit cannot exceed daily transfer limit"
            );
        }
    }
}
