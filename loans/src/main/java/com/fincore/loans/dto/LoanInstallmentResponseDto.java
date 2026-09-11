package com.fincore.loans.dto;

import com.fincore.loans.constants.InstallmentStatus;

import java.time.LocalDate;

/** One row of the repayment schedule. All money is in minor units. */
public record LoanInstallmentResponseDto(
        Long installmentId,
        Integer installmentNumber,
        LocalDate dueDate,
        Long principalAmount,
        Long interestAmount,
        Long emiAmount,
        Long paidAmount,
        Long outstandingAmount,
        Long penaltyAmount,
        Long penaltyPaidAmount,
        Long penaltyOutstanding,
        Long totalOutstanding,
        InstallmentStatus status,
        LocalDate paidDate
) {}
