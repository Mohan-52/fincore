package com.fincore.loans.service.impl;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.RepaymentStatus;
import com.fincore.loans.dto.LoanInstallmentResponseDto;
import com.fincore.loans.dto.LoanResponseDto;
import com.fincore.loans.dto.LoanSummaryResponseDto;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.exception.ResourceNotFoundException;
import com.fincore.loans.mapper.LoanMapper;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepaymentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.ILoanQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanQueryServiceImpl implements ILoanQueryService {

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;
    private final LoanRepaymentRepository repaymentRepository;

    @Override
    public LoanResponseDto getLoan(String loanNumber) {
        return LoanMapper.mapToDto(requireLoan(loanNumber));
    }

    @Override
    public List<LoanResponseDto> getLoansByAccountNumber(String accountNumber) {
        return loanRepository.findByAccountNumberOrderByIdDesc(accountNumber)
                .stream()
                .map(LoanMapper::mapToDto)
                .toList();
    }

    @Override
    public Page<LoanInstallmentResponseDto> getInstallments(String loanNumber,
                                                            Pageable pageable) {

        // Resolved first so an unknown loan is a 404 rather than an empty page.
        Loan loan = requireLoan(loanNumber);

        return installmentRepository.findByLoanId(loan.getId(), pageable)
                .map(LoanMapper::mapToDto);
    }

    @Override
    public LoanSummaryResponseDto getLoanSummary(String loanNumber) {

        Loan loan = requireLoan(loanNumber);
        Long loanId = loan.getId();

        long totalInstallments = installmentRepository.countByLoanId(loanId);
        long paidInstallments = installmentRepository.countByLoanIdAndStatus(
                loanId, InstallmentStatus.PAID);
        long overdueInstallments = installmentRepository.countByLoanIdAndStatus(
                loanId, InstallmentStatus.OVERDUE);

        // Anything neither settled nor overdue is still ahead of the customer.
        long pendingInstallments =
                totalInstallments - paidInstallments - overdueInstallments;

        Optional<LoanInstallment> nextDue = installmentRepository
                .findFirstByLoanIdAndStatusNotOrderByDueDateAscInstallmentNumberAsc(
                        loanId, InstallmentStatus.PAID
                );

        return new LoanSummaryResponseDto(
                loan.getLoanNumber(),
                loan.getStatus(),
                loan.getInterestRate(),

                loan.getPrincipalAmount(),
                loan.getEmiAmount(),
                loan.getTotalPayableAmount(),
                loan.getOutstandingAmount(),

                loan.getTenureMonths(),
                totalInstallments,
                paidInstallments,
                overdueInstallments,
                pendingInstallments,

                repaymentRepository.sumAmountByLoanIdAndStatus(
                        loanId, RepaymentStatus.SUCCESS),
                installmentRepository.sumPenaltyCharged(loanId),
                installmentRepository.sumPenaltyOutstanding(loanId),

                nextDue.map(LoanInstallment::getDueDate).orElse(null),
                nextDue.map(LoanInstallment::getTotalOutstanding).orElse(null),

                loan.getApprovedDate(),
                loan.getDisbursedDate(),
                loan.getClosedDate()
        );
    }

    private Loan requireLoan(String loanNumber) {
        return loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Loan not found: " + loanNumber
                        ));
    }
}
