package com.fincore.loans.dto;

import com.fincore.loans.constants.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Repayment progress for a loan: where it stands rather than how it was set up.
 * All money is in minor units.
 */
public record LoanSummaryResponseDto(

        String loanNumber,
        LoanStatus status,
        BigDecimal interestRate,

        Long principalAmount,
        Long emiAmount,
        Long totalPayableAmount,
        Long outstandingAmount,

        Integer tenureMonths,
        Long totalInstallments,
        Long paidInstallments,
        Long overdueInstallments,
        Long pendingInstallments,

        /** Sum of successful repayments recorded against this loan. */
        Long totalPaidAmount,
        Long totalPenaltyCharged,
        Long totalPenaltyOutstanding,

        /** Earliest unpaid installment, null once everything is settled. */
        LocalDate nextDueDate,
        Long nextDueAmount,

        LocalDate approvedDate,
        LocalDate disbursedDate,
        LocalDate closedDate
) {}
