package com.fincore.loans.service;

import com.fincore.loans.constants.AutoDebitOutcome;

import java.time.LocalDate;
import java.util.List;

/**
 * Automatic EMI deduction, one installment at a time.
 *
 * <p>Holds the collection policy; the scheduler owns only the schedule and the
 * batch loop.
 */
public interface IAutoDebitService {

    /**
     * Ids of installments due on or before {@code businessDate}, unpaid, on loans
     * that are still collectable.
     */
    List<Long> findDueInstallmentIds(LocalDate businessDate);

    /**
     * Attempts to collect one installment in its own transaction. Never throws for
     * an expected outcome such as insufficient funds; those are reported through
     * the returned {@link AutoDebitOutcome}.
     */
    AutoDebitOutcome processInstallment(Long installmentId);
}
