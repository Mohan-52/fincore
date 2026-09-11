package com.fincore.loans.dto;

import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.LoanType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Everything about a loan itself. All money is in minor units. */
public record LoanResponseDto(
        String loanNumber,
        String accountNumber,
        Long customerId,
        LoanType loanType,
        LoanStatus status,
        Long principalAmount,
        BigDecimal interestRate,
        Integer tenureMonths,
        Long emiAmount,
        Long totalPayableAmount,
        Long outstandingAmount,
        LocalDate approvedDate,
        LocalDate disbursedDate,
        LocalDate closedDate
) {}
