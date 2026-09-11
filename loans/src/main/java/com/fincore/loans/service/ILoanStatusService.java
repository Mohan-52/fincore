package com.fincore.loans.service;

import com.fincore.loans.entity.Loan;

/**
 * Decides when a loan changes status, and persists the change.
 *
 * <p>Whether a transition is legal is enforced by {@code Loan.transitionTo} against
 * {@code LoanStatusTransitions}; this decides which transition a business event
 * implies. Together they are the only path by which a loan status changes.
 */
public interface ILoanStatusService {

    /** APPROVED to DISBURSED, on successful disbursement. */
    void markDisbursed(Loan loan);

    /**
     * Reacts to a payment having been applied: closes the loan if everything is
     * settled, otherwise activates it or brings it back out of OVERDUE.
     */
    void refreshAfterPayment(Loan loan);

    /**
     * Moves the loan to OVERDUE when one of its installments could not be collected.
     * A loan still in DISBURSED is activated first, since OVERDUE is only reachable
     * from ACTIVE.
     */
    void markOverdue(Loan loan);

    /**
     * ACTIVE to FORECLOSED. Prepared for the foreclosure endpoint; nothing calls it
     * yet.
     */
    void foreclose(Loan loan);

    /** Whether every installment is paid and nothing is outstanding on the loan. */
    boolean isFullySettled(Loan loan);
}
