package com.fincore.loans.dto;

/**
 * Request body for the Accounts Service internal credit/debit API.
 * Amount is in minor units.
 */
public record BalanceOperationRequest(
        Long amount
) {}
