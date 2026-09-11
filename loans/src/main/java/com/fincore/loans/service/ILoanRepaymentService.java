package com.fincore.loans.service;

import com.fincore.loans.dto.LoanRepaymentRequestDto;
import com.fincore.loans.dto.LoanRepaymentResponseDto;

public interface ILoanRepaymentService {

    /**
     * Records a manual repayment against a single installment and debits the
     * customer's account for the amount paid.
     *
     * @throws com.fincore.loans.exception.ResourceNotFoundException if the loan or installment does not exist
     * @throws IllegalStateException if the loan is not repayable, the installment is already
     *                               paid or belongs to another loan, or the account cannot fund it
     */
    LoanRepaymentResponseDto repay(String loanNumber, LoanRepaymentRequestDto request);
}
