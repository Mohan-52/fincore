package com.fincore.accounts.mapper;

import com.fincore.accounts.dto.AccountLimit;
import com.fincore.accounts.entity.TransactionLimit;

public class TransactionLimitMapper {
    public static AccountLimit mapToDto(TransactionLimit transactionLimit){
        return new AccountLimit(
                transactionLimit.getDailyTransferLimit(),
                transactionLimit.getPerTransactionLimit(),
                transactionLimit.getDailyWithdrawalLimit(),
                transactionLimit.getDailyDepositLimit());
    }
}
