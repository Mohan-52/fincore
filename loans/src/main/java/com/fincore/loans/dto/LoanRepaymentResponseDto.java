package com.fincore.loans.dto;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.RepaymentStatus;

import java.time.LocalDate;

public record LoanRepaymentResponseDto(
        String repaymentReference,
        String loanNumber,
        Long installmentId,
        Long amountPaid,
        Long principalComponent,
        Long interestComponent,
        Long penaltyComponent,
        Long installmentOutstandingAmount,
        Long installmentPenaltyOutstanding,
        InstallmentStatus installmentStatus,
        Long loanOutstandingAmount,
        RepaymentStatus status,
        LocalDate paymentDate
) {}
