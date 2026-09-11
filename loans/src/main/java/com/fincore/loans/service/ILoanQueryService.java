package com.fincore.loans.service;

import com.fincore.loans.dto.LoanInstallmentResponseDto;
import com.fincore.loans.dto.LoanResponseDto;
import com.fincore.loans.dto.LoanSummaryResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Read-only views of a loan. Separate from {@code ILoanService}, which owns the
 * operations that change one.
 */
public interface ILoanQueryService {

    LoanResponseDto getLoan(String loanNumber);

    List<LoanResponseDto> getLoansByAccountNumber(String accountNumber);

    LoanSummaryResponseDto getLoanSummary(String loanNumber);

    Page<LoanInstallmentResponseDto> getInstallments(String loanNumber, Pageable pageable);
}
