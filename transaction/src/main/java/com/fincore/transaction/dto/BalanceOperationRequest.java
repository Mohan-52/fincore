package com.fincore.transaction.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BalanceOperationRequest(
        @NotNull
        @Positive
        Long amount
) {
}
