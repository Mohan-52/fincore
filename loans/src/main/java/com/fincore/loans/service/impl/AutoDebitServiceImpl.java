package com.fincore.loans.service.impl;

import com.fincore.loans.client.AccountsClient;
import com.fincore.loans.constants.AccountStatus;
import com.fincore.loans.constants.AutoDebitOutcome;
import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.dto.AccountDetailsDto;
import com.fincore.loans.dto.AccountsResponseDto;
import com.fincore.loans.dto.BalanceOperationRequest;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.entity.LoanRepayment;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepaymentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.IAutoDebitService;
import com.fincore.loans.service.ILoanStatusService;
import com.fincore.loans.service.IPenaltyCalculationService;
import com.fincore.loans.service.IRepaymentPostingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Automatic EMI deduction.
 *
 * <p>Collection is all-or-nothing: either the full amount due - remaining EMI plus
 * any accumulated penalty - is debited, or nothing is and the installment goes
 * overdue. A partial automatic debit would leave the customer short without
 * clearing the installment, so it is never done.
 *
 * <p>Each installment is processed in its own transaction so one failure does not
 * roll back the rest of the batch.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AutoDebitServiceImpl implements IAutoDebitService {

    private static final List<LoanStatus> COLLECTABLE_LOAN_STATUSES =
            List.of(LoanStatus.DISBURSED, LoanStatus.ACTIVE);

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;
    private final LoanRepaymentRepository repaymentRepository;
    private final IRepaymentPostingService repaymentPostingService;
    private final IPenaltyCalculationService penaltyCalculationService;
    private final ILoanStatusService loanStatusService;
    private final AccountsClient accountsClient;

    @Override
    @Transactional(readOnly = true)
    public List<Long> findDueInstallmentIds(LocalDate businessDate) {
        return installmentRepository.findDueInstallmentIds(
                businessDate,
                InstallmentStatus.PAID,
                COLLECTABLE_LOAN_STATUSES
        );
    }

    @Override
    @Transactional
    public AutoDebitOutcome processInstallment(Long installmentId) {

        LocalDate today = LocalDate.now();

        // Row-locked. Blocks against a concurrent manual repayment on the same
        // installment rather than both reading the same outstanding amount.
        Optional<LoanInstallment> maybeInstallment =
                installmentRepository.findByIdForUpdate(installmentId);

        if (maybeInstallment.isEmpty()) {
            log.warn("Auto-debit skipped: installment {} no longer exists", installmentId);
            return AutoDebitOutcome.SKIPPED;
        }

        LoanInstallment installment = maybeInstallment.get();

        // Re-checked under the lock: the state may have changed between the batch
        // query and now, for example a manual repayment that settled it.
        if (installment.getStatus() == InstallmentStatus.PAID) {
            log.info("Auto-debit skipped: installment {} is already paid", installmentId);
            return AutoDebitOutcome.SKIPPED;
        }

        // Idempotency guard: a re-run of the job on the same day must not charge
        // this installment a second time.
        boolean alreadyAttemptedToday =
                repaymentRepository.existsByInstallmentIdAndPaymentModeAndPaymentDate(
                        installmentId, PaymentMode.AUTO_DEBIT, today
                );

        if (alreadyAttemptedToday) {
            log.info(
                    "Auto-debit skipped: installment {} was already auto-debited on {}",
                    installmentId, today
            );
            return AutoDebitOutcome.SKIPPED;
        }

        Loan loan = loanRepository.findById(installment.getLoanId())
                .orElse(null);

        if (loan == null) {
            log.error(
                    "Auto-debit skipped: installment {} references missing loan {}",
                    installmentId, installment.getLoanId()
            );
            return AutoDebitOutcome.SKIPPED;
        }

        if (!COLLECTABLE_LOAN_STATUSES.contains(loan.getStatus())) {
            log.info(
                    "Auto-debit skipped: loan {} is in status {}",
                    loan.getLoanNumber(), loan.getStatus()
            );
            return AutoDebitOutcome.SKIPPED;
        }

        // Everything owed on the installment: remaining EMI plus uncollected penalty.
        long amountDue = installment.getTotalOutstanding();

        if (amountDue <= 0L) {
            log.warn(
                    "Auto-debit skipped: installment {} has nothing outstanding but status {}",
                    installmentId, installment.getStatus()
            );
            return AutoDebitOutcome.SKIPPED;
        }

        AccountDetailsDto accountDetails =
                accountsClient.getAccountDetails(loan.getAccountNumber());

        AccountsResponseDto account = accountDetails.account();

        if (account.status() != AccountStatus.ACTIVE) {
            log.warn(
                    "Auto-debit failed for loan {} installment {}: account {} is {}",
                    loan.getLoanNumber(), installmentId,
                    loan.getAccountNumber(), account.status()
            );
            markOverdue(loan, installment);
            return AutoDebitOutcome.ACCOUNT_NOT_ACTIVE;
        }

        long balance = zeroIfNull(account.balance());

        // The full amount due must be available. No partial automatic debit.
        if (balance < amountDue) {
            log.warn(
                    "Auto-debit failed for loan {} installment {}: balance {} < due {}",
                    loan.getLoanNumber(), installmentId, balance, amountDue
            );
            markOverdue(loan, installment);
            return AutoDebitOutcome.INSUFFICIENT_FUNDS;
        }

        LoanRepayment repayment = repaymentPostingService.post(
                loan, installment, amountDue, PaymentMode.AUTO_DEBIT
        );

        // Debit last: if it fails, this transaction rolls back and neither the
        // installment update nor the repayment record survives. The reverse case -
        // debit succeeds, commit does not - still needs an idempotency key on the
        // Accounts debit API, as noted for manual repayment and disbursement.
        accountsClient.debitAccount(
                account.accountId(),
                new BalanceOperationRequest(amountDue)
        );

        log.info(
                "Auto-debited {} for loan {} installment {} (repayment {}, penalty portion {})",
                amountDue, loan.getLoanNumber(), installmentId,
                repayment.getRepaymentReference(), repayment.getPenaltyAmount()
        );

        return AutoDebitOutcome.COLLECTED;
    }

    /**
     * Marks the installment overdue without debiting anything, and charges the
     * penalty once.
     *
     * <p>The penalty is applied only on the transition into OVERDUE. Because an
     * overdue installment stays OVERDUE until it is fully paid, this means a given
     * installment is penalised exactly once no matter how often the job runs.
     * Charging per day of delay instead would need a {@code lastPenaltyAppliedDate}
     * on the installment to stay idempotent.
     *
     * <p>The penalty is added to the loan outstanding balance as well, because it is
     * part of what must eventually be repaid.
     */
    private void markOverdue(Loan loan, LoanInstallment installment) {

        // Defensive: callers already skip settled installments, but nothing here
        // should ever move a fully-paid installment back into OVERDUE.
        if (installment.getTotalOutstanding() <= 0L) {
            log.warn(
                    "Refusing to mark installment {} overdue: nothing is outstanding",
                    installment.getId()
            );
            return;
        }

        if (installment.getStatus() == InstallmentStatus.OVERDUE) {
            log.info(
                    "Installment {} is already overdue; penalty not charged again "
                            + "(outstanding {}, of which penalty {})",
                    installment.getId(),
                    installment.getTotalOutstanding(),
                    installment.getPenaltyOutstanding()
            );
            return;
        }

        // Charged on the unpaid EMI, not on the total, so penalties never compound.
        long penalty = penaltyCalculationService.calculatePenalty(
                zeroIfNull(installment.getOutstandingAmount())
        );

        installment.setStatus(InstallmentStatus.OVERDUE);
        installment.setPenaltyAmount(zeroIfNull(installment.getPenaltyAmount()) + penalty);

        installmentRepository.save(installment);

        if (penalty > 0L) {
            loan.setOutstandingAmount(zeroIfNull(loan.getOutstandingAmount()) + penalty);
            loanRepository.save(loan);
        }

        loanStatusService.markOverdue(loan);

        log.info(
                "Installment {} marked OVERDUE with penalty {} (nothing debited); "
                        + "loan {} now owes {}",
                installment.getId(), penalty,
                loan.getLoanNumber(), loan.getOutstandingAmount()
        );
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
