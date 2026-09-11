package com.fincore.loans.service.impl;

import com.fincore.loans.client.AccountsClient;
import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.LoanStatusTransitions;
import com.fincore.loans.exception.InvalidLoanStatusTransitionException;
import com.fincore.loans.dto.AccountDetailsDto;
import com.fincore.loans.dto.AccountsResponseDto;
import com.fincore.loans.dto.BalanceOperationRequest;
import com.fincore.loans.dto.LoanAmounts;
import com.fincore.loans.dto.LoanDisbursementResponseDto;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanApplication;
import com.fincore.loans.exception.ResourceNotFoundException;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.IEmiCalculationService;
import com.fincore.loans.service.IInterestRateService;
import com.fincore.loans.service.ILoanService;
import com.fincore.loans.service.ILoanStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements ILoanService {
    private final LoanRepository loanRepository;
    private final IInterestRateService interestRateService;
    private final IEmiCalculationService emiCalculationService;
    private final AccountsClient accountsClient;
    private final ILoanStatusService loanStatusService;


    @Override
    public void createLoan(LoanApplication application) {

        BigDecimal interestRate =
                interestRateService.determineInterestRate(
                        application.getLoanType(),
                        application.getRiskLevel()
                );

        LoanAmounts amounts =
                emiCalculationService.calculateLoanAmounts(
                        application.getRequestedAmount(),
                        interestRate,
                        application.getTenureMonths()
                );

        Loan loan = Loan.builder()
                .loanNumber(generateLoanNumber())
                .applicationId(application.getId())
                .customerId(application.getCustomerId())
                .accountId(application.getAccountId())
                .accountNumber(application.getAccountNumber())
                .loanType(application.getLoanType())
                .principalAmount(application.getRequestedAmount())
                .interestRate(interestRate)
                .tenureMonths(application.getTenureMonths())
                .emiAmount(amounts.emiAmount())
                .totalPayableAmount(amounts.totalPayableAmount())
                .status(LoanStatus.APPROVED)
                .approvedDate(LocalDate.now())
                .outstandingAmount(amounts.totalPayableAmount())
                .build();

        Loan savedLoan=loanRepository.save(loan);
    }

    @Override
    @Transactional
    public LoanDisbursementResponseDto disburseLoan(String loanNumber) {

        // Row-locked read: a concurrent disburse call for the same loan blocks here
        // until this transaction commits, and then fails the legality check below.
        Loan loan = loanRepository.findByLoanNumberForUpdate(loanNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Loan not found: " + loanNumber
                        ));

        // Checked up front, against the same lifecycle table the transition enforces,
        // so an already-disbursed loan fails before the call out to Accounts rather
        // than after it. The transition itself remains the authority.
        if (!LoanStatusTransitions.isAllowed(loan.getStatus(), LoanStatus.DISBURSED)) {
            throw new InvalidLoanStatusTransitionException(
                    loanNumber, loan.getStatus(), LoanStatus.DISBURSED
            );
        }

        AccountDetailsDto accountDetails =
                accountsClient.getAccountDetails(loan.getAccountNumber());

        AccountsResponseDto account = accountDetails.account();

        if (account.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Linked account is not active: " + loan.getAccountNumber()
            );
        }

        // Duplicate disbursement is prevented here: APPROVED -> DISBURSED is the only
        // legal move into DISBURSED, so a repeat call is rejected by the lifecycle
        // rules rather than crediting the account again.
        loanStatusService.markDisbursed(loan);

        // The credit is deliberately the last step: if it fails, this transaction
        // rolls back and the loan stays APPROVED with no money moved.
        //
        // The remaining gap is the reverse case - the credit succeeds but the commit
        // does not. The account is credited while the loan stays APPROVED, so it can
        // be disbursed again. Closing this needs a transactionReference persisted on
        // the loan and honoured by the Accounts credit API as an idempotency key,
        // so a replay of the same reference is a no-op. The API takes no such field
        // today, so this is left for the follow-up noted in the ticket.
        accountsClient.creditAccount(
                account.accountId(),
                new BalanceOperationRequest(loan.getPrincipalAmount())
        );

        return new LoanDisbursementResponseDto(
                loan.getLoanNumber(),
                loan.getAccountNumber(),
                loan.getPrincipalAmount(),
                loan.getStatus(),
                loan.getDisbursedDate()
        );
    }

    private String generateLoanNumber(){
        long sequence = loanRepository.getNextLoanSequence();
        int year = LocalDate.now().getYear();

        return String.format("LN%d%06d", year, sequence);
    }
}
