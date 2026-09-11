package com.fincore.loans.dto;

import com.fincore.loans.constants.LoanStatus;

import java.time.LocalDate;

public record LoanDisbursementResponseDto(
        String loanNumber,
        String accountNumber,
        Long disbursedAmount,
        LoanStatus status,
        LocalDate disbursedDate
) {}
