package com.fincore.loans.dto;

import com.fincore.loans.constants.EmploymentType;
import com.fincore.loans.constants.LoanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanApplicationRequestDto(

        @NotBlank
        String accountNumber,

        @NotNull
        LoanType loanType,

        @NotNull
        @Positive
        Long requestedAmount,

        @Positive
        int tenureMonths,

        @NotBlank
        String purpose,

        @NotNull
        @Positive
        Long monthlyIncome,

        @NotNull
        EmploymentType employmentType
) {}