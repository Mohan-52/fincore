package com.fincore.accounts.service;

import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.dto.AccountsResponseDto;
import com.fincore.accounts.dto.CreateAccountRequestDto;
import com.fincore.accounts.entity.Accounts;

import java.util.List;

public interface IAccountsService {
    Accounts createAccount(CreateAccountRequestDto request);
    AccountsResponseDto getAccountById(String accountNumber);
    Accounts updateAccountStatus(String accountNumber, AccountStatus status);
    void debit(Long accountId, Long amount);
    void credit(Long accountId, Long amount);
}
