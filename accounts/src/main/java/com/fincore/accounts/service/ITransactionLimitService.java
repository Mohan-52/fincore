package com.fincore.accounts.service;

import com.fincore.accounts.dto.AccountLimit;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.TransactionLimit;

public interface ITransactionLimitService {
    AccountLimit getLimits(String accountNumber);
    TransactionLimit createDefaultLimits(Accounts accounts);
    AccountLimit updateLimits(String accountNumber, AccountLimit accountLimit);
}
