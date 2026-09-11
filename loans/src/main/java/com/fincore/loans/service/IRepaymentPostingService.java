package com.fincore.loans.service;

import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.entity.LoanRepayment;

/**
 * Applies a payment to an installment and its loan, and records the repayment.
 *
 * <p>Shared by manual repayment and automatic EMI deduction so the two cannot
 * drift apart in how they split interest and principal or advance installment
 * state. Callers remain responsible for validating the loan and installment,
 * checking the account balance and performing the debit.
 */
public interface IRepaymentPostingService {

    /**
     * Settles {@code amount} (minor units) against the installment, interest first
     * and then principal, updates the installment and loan outstanding amounts and
     * persists a {@link LoanRepayment}.
     *
     * <p>Must be called inside a transaction, with the loan and installment already
     * locked by the caller.
     */
    LoanRepayment post(Loan loan,
                       LoanInstallment installment,
                       long amount,
                       PaymentMode paymentMode);
}
