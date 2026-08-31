package com.fincore.transaction.dto;

public record AccountLimit(
        Long dailyTransfer,
        Long perTransaction,
        Long dailyWithdrawal,
        Long dailyDeposit
) {}
