package com.fincore.loans.service;

import com.fincore.loans.dto.LoanApplicationResponseDto;
import com.fincore.loans.dto.LoanApplicationRequestDto;

import java.util.List;

public interface ILoanApplicationService {
    LoanApplicationResponseDto applyForLoan(LoanApplicationRequestDto request);
    LoanApplicationResponseDto getLoanApplicationByAppNum(String applicationNumber);
    List<LoanApplicationResponseDto> getCustomersLoansApplications(Long id);
    List<LoanApplicationResponseDto> getApplicationsByAccountNumber(String accountNumber);
    LoanApplicationResponseDto approveLoan(String applicationNumber);

    /**
     * Declines an undecided application and records why.
     *
     * @param reason free-text decision note; a default is recorded when blank
     */
    LoanApplicationResponseDto rejectLoan(String applicationNumber, String reason);
}
