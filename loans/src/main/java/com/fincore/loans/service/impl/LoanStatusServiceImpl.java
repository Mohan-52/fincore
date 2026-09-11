package com.fincore.loans.service.impl;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.ILoanStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanStatusServiceImpl implements ILoanStatusService {

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;

    @Override
    public void markDisbursed(Loan loan) {
        apply(loan, LoanStatus.DISBURSED);
    }

    @Override
    public void refreshAfterPayment(Loan loan) {

        if (isFullySettled(loan)) {
            // CLOSED is not reachable from DISBURSED, so a loan settled without ever
            // being activated passes through ACTIVE on the way.
            activateIfNeeded(loan);
            apply(loan, LoanStatus.CLOSED);

            log.info(
                    "Loan {} fully settled; closed on {}",
                    loan.getLoanNumber(), loan.getClosedDate()
            );
            return;
        }

        if (loan.getStatus() == LoanStatus.DISBURSED) {
            apply(loan, LoanStatus.ACTIVE);
            return;
        }

        // Back out of OVERDUE once no installment is overdue any more.
        if (loan.getStatus() == LoanStatus.OVERDUE && !hasOverdueInstallments(loan)) {
            apply(loan, LoanStatus.ACTIVE);
        }
    }

    @Override
    public void markOverdue(Loan loan) {

        if (loan.getStatus() == LoanStatus.OVERDUE) {
            return;
        }

        activateIfNeeded(loan);
        apply(loan, LoanStatus.OVERDUE);
    }

    @Override
    public void foreclose(Loan loan) {
        apply(loan, LoanStatus.FORECLOSED);
    }

    @Override
    public boolean isFullySettled(Loan loan) {

        if (zeroIfNull(loan.getOutstandingAmount()) > 0L) {
            return false;
        }

        long installmentCount = installmentRepository.countByLoanId(loan.getId());

        // A loan with no schedule at all is not "fully paid" - it is unscheduled.
        // Without this guard an empty schedule would read as nothing left to pay.
        if (installmentCount == 0L) {
            log.warn(
                    "Loan {} has no installments; not treating it as settled",
                    loan.getLoanNumber()
            );
            return false;
        }

        return installmentRepository.countByLoanIdAndStatusNot(
                loan.getId(), InstallmentStatus.PAID
        ) == 0L;
    }

    /** DISBURSED loans are activated so that ACTIVE-only transitions become reachable. */
    private void activateIfNeeded(Loan loan) {
        if (loan.getStatus() == LoanStatus.DISBURSED) {
            apply(loan, LoanStatus.ACTIVE);
        }
    }

    private boolean hasOverdueInstallments(Loan loan) {
        return installmentRepository.countByLoanIdAndStatus(
                loan.getId(), InstallmentStatus.OVERDUE
        ) > 0L;
    }

    /**
     * Applies one transition. Legality is enforced inside the entity, so an invalid
     * move throws rather than being silently written.
     */
    private void apply(Loan loan, LoanStatus target) {

        LoanStatus from = loan.getStatus();

        loan.transitionTo(target);
        loanRepository.save(loan);

        log.info("Loan {} moved {} -> {}", loan.getLoanNumber(), from, target);
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
