package com.fincore.loans.service.impl;

import com.fincore.loans.LoansApplication;
import com.fincore.loans.client.AccountsClient;
import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.CustomerStatus;
import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.dto.*;
import com.fincore.loans.entity.LoanApplication;
import com.fincore.loans.mapper.LoanApplicationMapper;
import com.fincore.loans.repository.LoanApplicationRepository;
import com.fincore.loans.service.ICreditScoreService;
import com.fincore.loans.service.ILoanApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationServiceImpl implements ILoanApplicationService {

    private final LoanApplicationRepository loansAppRepo;
    private final AccountsClient accountsClient;
    private final ICreditScoreService creditScoreService;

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
                        .creditScore(creditScoreService.getCreditScore(customer.customerId()))
                        .requestedAmount(request.requestedAmount())
                        .purpose(request.purpose())
                        .accountId(account.accountId())
                        .accountNumber(account.accountNumber())
                        .employmentType(request.employmentType())
                        .status(LoanApplicationStatus.PENDING)
                        .build();

        LoanApplication saved =
                loansAppRepo.save(loanApplication);

        return LoanApplicationMapper.mapToDto(saved);
    }

    @Override
    public LoanApplicationResponseDto getLoanApplicationByAppNum(String applicationNumber) {
        LoanApplication loanApplication=loansAppRepo.findByApplicationNumber(applicationNumber)
                .orElseThrow(()->new RuntimeException("Loan Application not found"));
        return LoanApplicationMapper.mapToDto(loanApplication);
    }

    @Override
    public List<LoanApplicationResponseDto> getCustomersLoansApplications(Long id) {
        return loansAppRepo.findByCustomerId(id)
                .stream()
                .map(LoanApplicationMapper::mapToDto)
                .toList();
    }


    private String loanApplicationNumberGenerator() {
        long sequence = loansAppRepo.getNextLoanApplicationSequence();
        int year = LocalDate.now().getYear();

        return String.format("LNAPP%d%06d", year, sequence);
    }



}
