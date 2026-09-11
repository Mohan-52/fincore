package com.fincore.loans.dto;

/**
 * The derived monetary amounts for a loan, all in minor units.
 *
 * <p>{@code finalInstallmentAmount} may differ from {@code emiAmount} by a few
 * minor units: it absorbs the rounding residual so that the repayment schedule
 * clears the principal exactly. The following identities always hold:
 *
 * <pre>
 *   totalPayableAmount = (tenureMonths - 1) * emiAmount + finalInstallmentAmount
 *   sum of principal components across the schedule = principal
 * </pre>
 */
public record LoanAmounts(
        Long emiAmount,
        Long totalPayableAmount,
        Long finalInstallmentAmount
) {}
