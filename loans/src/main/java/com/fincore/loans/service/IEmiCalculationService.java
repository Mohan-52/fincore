package com.fincore.loans.service;

import com.fincore.loans.dto.LoanAmounts;

import java.math.BigDecimal;

public interface IEmiCalculationService {

    /**
     * Calculates the monthly EMI for a reducing-balance loan.
     *
     * @param principalAmount   principal in minor units (never null, must be positive)
     * @param annualInterestRate annual rate as a percentage, e.g. 11.00 (must not be negative)
     * @param tenureMonths      number of monthly installments (must be positive)
     * @return the EMI in minor units, rounded HALF_UP
     */
    Long calculateEmi(Long principalAmount,
                      BigDecimal annualInterestRate,
                      Integer tenureMonths);

    /**
     * Calculates the EMI together with the total payable amount and the adjusted
     * final installment, by walking the reducing-balance schedule.
     *
     * <p>The total payable is derived from the schedule rather than as
     * {@code emi * tenureMonths}, so that the installments reconcile exactly with
     * principal plus interest once the schedule is generated.
     */
    LoanAmounts calculateLoanAmounts(Long principalAmount,
                                     BigDecimal annualInterestRate,
                                     Integer tenureMonths);
}
