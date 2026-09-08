package com.fincore.loans.service;

import com.fincore.loans.dto.LoanApplicationResponseDto;
import com.fincore.loans.dto.LoanApplicationRequestDto;

import java.util.List;

public interface ILoanApplicationService {
    LoanApplicationResponseDto applyForLoan(LoanApplicationRequestDto request);
    LoanApplicationResponseDto getLoanApplicationByAppNum(String applicationNumber);
    List<LoanApplicationResponseDto> getCustomersLoansApplications(Long id);
}
