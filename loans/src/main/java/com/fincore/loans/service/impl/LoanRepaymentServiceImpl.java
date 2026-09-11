package com.fincore.loans.service.impl;

import com.fincore.loans.client.AccountsClient;
import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.dto.AccountDetailsDto;
import com.fincore.loans.dto.AccountsResponseDto;
import com.fincore.loans.dto.BalanceOperationRequest;
import com.fincore.loans.dto.LoanRepaymentRequestDto;
import com.fincore.loans.dto.LoanRepaymentResponseDto;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.entity.LoanRepayment;
import com.fincore.loans.exception.ResourceNotFoundException;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.ILoanRepaymentService;
import com.fincore.loans.service.IRepaymentPostingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Manual (customer-initiated) loan repayment.
 *
 * <p>Validates the loan, installment and account, then hands the money to
 * {@link IRepaymentPostingService}, which is shared with automatic EMI deduction so
 * the two cannot drift apart in how they settle interest and principal. Repayments
 * recorded here are always {@link PaymentMode#MANUAL}.
 */
@Service
@RequiredArgsConstructor
public class LoanRepaymentServiceImpl implements ILoanRepaymentService {

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;
    private final IRepaymentPostingService repaymentPostingService;
    private final AccountsClient accountsClient;

    @Override
    @Transactional
    public LoanRepaymentResponseDto repay(String loanNumber,
                                          LoanRepaymentRequestDto request) {

        // Row-locked reads. Two concurrent repayments for the same installment
        // serialise here instead of both reading the same outstanding amount and
        // each debiting the account in full.
        Loan loan = loanRepository.findByLoanNumberForUpdate(loanNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Loan not found: " + loanNumber
                        ));

        if (loan.getStatus() != LoanStatus.DISBURSED
                && loan.getStatus() != LoanStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Loan cannot accept repayments in status: " + loan.getStatus()
            );
        }

        LoanInstallment installment =
                installmentRepository.findByIdForUpdate(request.installmentId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Installment not found: " + request.installmentId()
                                ));

        if (!installment.getLoanId().equals(loan.getId())) {
            throw new IllegalStateException(
                    "Installment " + installment.getId()
                            + " does not belong to loan " + loanNumber
            );
        }

        if (installment.getStatus() == InstallmentStatus.PAID) {
            throw new IllegalStateException(
                    "Installment " + installment.getId() + " is already fully paid"
            );
        }

        long amount = request.amount();

        // Both the remaining EMI and any accumulated penalty are payable here; the
        // posting service settles penalty first, then interest, then principal.
        long totalOutstanding = installment.getTotalOutstanding();

        if (amount > totalOutstanding) {
            throw new IllegalArgumentException(
                    "Repayment amount " + amount
                            + " exceeds the installment outstanding amount "
                            + totalOutstanding
                            + " (EMI " + zeroIfNull(installment.getOutstandingAmount())
                            + " + penalty " + installment.getPenaltyOutstanding() + ")"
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

        if (zeroIfNull(account.balance()) < amount) {
            throw new IllegalStateException(
                    "Insufficient account balance to repay " + amount
            );
        }

        LoanRepayment savedRepayment = repaymentPostingService.post(
                loan, installment, amount, PaymentMode.MANUAL
        );

        // The debit is deliberately the last step: if it fails, this transaction
        // rolls back and neither the installment update nor the repayment record
        // survives.
        //
        // The remaining gap is the reverse case - the debit succeeds but the commit
        // does not, leaving the customer debited with no repayment recorded. The
        // Accounts debit API accepts no idempotency key and returns no transaction
        // reference, which is also why LoanRepayment.transactionReference is left
        // unset here. Same follow-up as disbursement.
        accountsClient.debitAccount(
                account.accountId(),
                new BalanceOperationRequest(amount)
        );

        return new LoanRepaymentResponseDto(
                savedRepayment.getRepaymentReference(),
                loan.getLoanNumber(),
                installment.getId(),
                amount,
                savedRepayment.getPrincipalComponent(),
                savedRepayment.getInterestComponent(),
                savedRepayment.getPenaltyAmount(),
                installment.getOutstandingAmount(),
                installment.getPenaltyOutstanding(),
                installment.getStatus(),
                loan.getOutstandingAmount(),
                savedRepayment.getStatus(),
                savedRepayment.getPaymentDate()
        );
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
