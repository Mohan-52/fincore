package com.fincore.loans.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanRepaymentRequestDto(

        @NotNull
        Long installmentId,

        /** Amount in minor units. */
        @NotNull
        @Positive
        Long amount
) {}
