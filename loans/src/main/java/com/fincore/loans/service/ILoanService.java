package com.fincore.loans.service;

import com.fincore.loans.dto.LoanDisbursementResponseDto;
import com.fincore.loans.entity.LoanApplication;

public interface ILoanService {

    void createLoan(LoanApplication application);

    /**
     * Disburses an approved loan by crediting its principal to the linked account.
     *
     * @throws com.fincore.loans.exception.ResourceNotFoundException if no such loan
     * @throws IllegalStateException if the loan is not APPROVED or the account is not ACTIVE
     */
    LoanDisbursementResponseDto disburseLoan(String loanNumber);
}
