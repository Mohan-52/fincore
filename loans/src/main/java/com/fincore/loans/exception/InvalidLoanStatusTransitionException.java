package com.fincore.loans.exception;

import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.LoanStatusTransitions;

public class InvalidLoanStatusTransitionException extends IllegalStateException {

    public InvalidLoanStatusTransitionException(String loanNumber,
                                                LoanStatus from,
                                                LoanStatus to) {
        super(String.format(
                "Loan %s cannot move from %s to %s; allowed from %s: %s",
                loanNumber, from, to, from, LoanStatusTransitions.allowedTargets(from)
        ));
    }
}
