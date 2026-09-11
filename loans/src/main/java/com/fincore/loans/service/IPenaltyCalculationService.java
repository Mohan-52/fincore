package com.fincore.loans.service;

public interface IPenaltyCalculationService {

    /**
     * Penalty (minor units) charged when an installment goes overdue.
     *
     * @param overdueAmount the uncollected outstanding amount of the installment
     */
    Long calculatePenalty(Long overdueAmount);
}
