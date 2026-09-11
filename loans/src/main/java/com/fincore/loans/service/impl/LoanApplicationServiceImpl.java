package com.fincore.loans.service.impl;

import com.fincore.loans.client.AccountsClient;
import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.CustomerStatus;
import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.RiskLevel;
import com.fincore.loans.dto.*;
import com.fincore.loans.entity.LoanApplication;
import com.fincore.loans.exception.ResourceNotFoundException;
import com.fincore.loans.mapper.LoanApplicationMapper;
import com.fincore.loans.repository.LoanApplicationRepository;
import com.fincore.loans.service.ICreditRiskService;
import com.fincore.loans.service.ILoanApplicationService;
import com.fincore.loans.service.ILoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationServiceImpl implements ILoanApplicationService {

    /** Applications below this score are declined at intake without review. */
    private static final int MINIMUM_CREDIT_SCORE = 600;

    private static final String DEFAULT_REJECTION_REASON =
            "Rejected on review; no reason recorded";

    private final LoanApplicationRepository loansAppRepo;
    private final AccountsClient accountsClient;
    private final ICreditRiskService creditScoreService;
    private final ILoanService loanService;

    @Override
    public LoanApplicationResponseDto applyForLoan(
            LoanApplicationRequestDto request) {

        AccountDetailsDto accountDetails =
                accountsClient.getAccountDetails(request.accountNumber());

        AccountsResponseDto account = accountDetails.account();
        CustomerDto customer = accountDetails.customer();

        if (account.status() != AccountStatus.ACTIVE ||
                customer.status() != CustomerStatus.ACTIVE) {

            throw new RuntimeException(
                    "Customer and account needs to be active"
            );
        }

        int creditScore=creditScoreService.getCreditScore(customer.customerId());
        RiskLevel riskLevel=creditScoreService.determineRiskLevel(creditScore);

        boolean autoRejected = creditScore < MINIMUM_CREDIT_SCORE;

        LoanApplicationStatus status = autoRejected
                ? LoanApplicationStatus.REJECTED
                : LoanApplicationStatus.UNDER_REVIEW;

        // An auto-rejection is still a decision, so it carries the same information
        // a manual rejection does.
        String rejectionReason = autoRejected
                ? "Credit score " + creditScore + " is below the minimum of " + MINIMUM_CREDIT_SCORE
                : null;

        LoanApplication loanApplication =
                LoanApplication.builder()
                        .applicationNumber(
                                loanApplicationNumberGenerator()
                        )
                        .appliedAt(LocalDateTime.now())
                        .loanType(request.loanType())
                        .customerId(customer.customerId())
                        .monthlyIncome(request.monthlyIncome())
                        .tenureMonths(request.tenureMonths())
                        .creditScore(creditScore)
                        .riskLevel(riskLevel)
                        .requestedAmount(request.requestedAmount())
                        .purpose(request.purpose())
                        .accountId(account.accountId())
                        .accountNumber(account.accountNumber())
                        .employmentType(request.employmentType())
                        .status(status)
                        .rejectionReason(rejectionReason)
                        .reviewedAt(autoRejected ? LocalDateTime.now() : null)
                        .build();

        LoanApplication saved =
                loansAppRepo.save(loanApplication);

        return LoanApplicationMapper.mapToDto(saved);
    }

    @Override
    public LoanApplicationResponseDto getLoanApplicationByAppNum(String applicationNumber) {
        return LoanApplicationMapper.mapToDto(requireApplication(applicationNumber));
    }

    @Override
    public List<LoanApplicationResponseDto> getCustomersLoansApplications(Long id) {
        return loansAppRepo.findByCustomerId(id)
                .stream()
                .map(LoanApplicationMapper::mapToDto)
                .toList();
    }

    @Override
    public List<LoanApplicationResponseDto> getApplicationsByAccountNumber(String accountNumber) {
        return loansAppRepo.findByAccountNumberOrderByIdDesc(accountNumber)
                .stream()
                .map(LoanApplicationMapper::mapToDto)
                .toList();
    }

    @Override
    @Transactional
    public LoanApplicationResponseDto approveLoan(String applicationNumber) {

        LoanApplication application = requireApplication(applicationNumber);

        // APPROVED is only reachable from an undecided status, and is terminal, so
        // this rejects both a second approval and an approval after a rejection.
        application.approve();

        LoanApplication saved = loansAppRepo.save(application);

        loanService.createLoan(saved);

        return LoanApplicationMapper.mapToDto(saved);
    }

    @Override
    @Transactional
    public LoanApplicationResponseDto rejectLoan(String applicationNumber, String reason) {

        LoanApplication application = requireApplication(applicationNumber);

        String decisionReason =
                (reason == null || reason.isBlank()) ? DEFAULT_REJECTION_REASON : reason.trim();

        // REJECTED is likewise terminal, so a rejection after an approval is refused.
        application.reject(decisionReason);

        return LoanApplicationMapper.mapToDto(loansAppRepo.save(application));
    }

    private LoanApplication requireApplication(String applicationNumber) {
        return loansAppRepo.findByApplicationNumber(applicationNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Loan application not found: " + applicationNumber
                        ));
    }


    private String loanApplicationNumberGenerator() {
        long sequence = loansAppRepo.getNextLoanApplicationSequence();
        int year = LocalDate.now().getYear();

        return String.format("LNAPP%d%06d", year, sequence);
    }



}
