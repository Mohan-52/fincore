package com.fincore.loans.service;

import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;

import java.math.BigDecimal;

public interface IInterestRateService {

    /**
     * Determines the annual interest rate (in percent) for a loan
     * based on the loan type and the applicant's risk level.
     * Rates are project-specific and never supplied by the customer.
     */
    BigDecimal determineInterestRate(LoanType loanType, RiskLevel riskLevel);
}
