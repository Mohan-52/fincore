package com.fincore.loans.exception;

import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.LoanApplicationStatusTransitions;

public class InvalidLoanApplicationStatusTransitionException extends IllegalStateException {

    public InvalidLoanApplicationStatusTransitionException(String applicationNumber,
                                                           LoanApplicationStatus from,
                                                           LoanApplicationStatus to) {
        super(String.format(
                "Loan application %s cannot move from %s to %s; allowed from %s: %s",
                applicationNumber, from, to, from,
                LoanApplicationStatusTransitions.allowedTargets(from)
        ));
    }
}
