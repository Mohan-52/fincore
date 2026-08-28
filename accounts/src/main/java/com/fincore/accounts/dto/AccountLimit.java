package com.fincore.accounts.dto;

public record  AccountLimit(
        Long dailyTransfer,
        Long perTransaction,
        Long dailyWithdrawal,
        Long dailyDeposit
) {}
