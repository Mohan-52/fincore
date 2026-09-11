package com.fincore.loans.service.impl;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.constants.RepaymentStatus;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.entity.LoanRepayment;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepaymentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.ILoanStatusService;
import com.fincore.loans.service.IRepaymentPostingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Applies a payment to an installment and records the repayment.
 *
 * <p>Settlement waterfall: <strong>penalty, then interest, then principal</strong>.
 * Penalty is taken first so that an installment cannot be reported as settled while
 * a charge against it is still outstanding; interest before principal so a partial
 * payment does not reduce principal while interest is still owed.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RepaymentPostingServiceImpl implements IRepaymentPostingService {

    private final LoanRepository loanRepository;
    private final LoanInstallmentRepository installmentRepository;
    private final LoanRepaymentRepository repaymentRepository;
    private final ILoanStatusService loanStatusService;

    @Override
    public LoanRepayment post(Loan loan,
                              LoanInstallment installment,
                              long amount,
                              PaymentMode paymentMode) {

        // 1. Penalty first.
        long penaltyComponent = Math.min(amount, installment.getPenaltyOutstanding());
        long towardsEmi = amount - penaltyComponent;

        // 2. Then interest, against the EMI portion only. paidAmount tracks EMI
        //    (principal + interest); penalty collections are tracked separately, so
        //    this split stays correct when a payment settles both.
        long interestDue = zeroIfNull(installment.getInterestAmount());
        long emiAlreadyPaid = zeroIfNull(installment.getPaidAmount());
        long interestAlreadyPaid = Math.min(emiAlreadyPaid, interestDue);
        long interestComponent = Math.min(towardsEmi, interestDue - interestAlreadyPaid);

        // 3. Whatever is left reduces principal.
        long principalComponent = towardsEmi - interestComponent;

        installment.setPenaltyPaidAmount(
                zeroIfNull(installment.getPenaltyPaidAmount()) + penaltyComponent
        );
        installment.setPaidAmount(emiAlreadyPaid + towardsEmi);
        installment.setOutstandingAmount(
                zeroIfNull(installment.getOutstandingAmount()) - towardsEmi
        );

        applyStatus(installment);

        installmentRepository.save(installment);

        // The loan's outstanding balance covers penalty too, since penalty is part of
        // what must eventually be repaid and was added to it when the penalty was
        // charged. Reducing it by the full payment keeps it able to reach zero.
        loan.setOutstandingAmount(
                zeroIfNull(loan.getOutstandingAmount()) - amount
        );

        loanRepository.save(loan);

        LoanRepayment repayment = LoanRepayment.builder()
                .repaymentReference(generateRepaymentReference())
                .loanId(loan.getId())
                .installmentId(installment.getId())
                .amount(amount)
                .penaltyAmount(penaltyComponent)
                .principalComponent(principalComponent)
                .interestComponent(interestComponent)
                .status(RepaymentStatus.SUCCESS)
                .paymentDate(LocalDate.now())
                .paymentMode(paymentMode)
                .build();

        LoanRepayment saved = repaymentRepository.save(repayment);

        // Lifecycle is centralised: this decides nothing about status itself, it
        // just reports that a payment landed.
        loanStatusService.refreshAfterPayment(loan);

        log.debug(
                "Posted {} repayment {} of {} to installment {} "
                        + "(penalty {}, interest {}, principal {}), installment now {} "
                        + "with {} outstanding",
                paymentMode, saved.getRepaymentReference(), amount, installment.getId(),
                penaltyComponent, interestComponent, principalComponent,
                installment.getStatus(), installment.getTotalOutstanding()
        );

        return saved;
    }

    /**
     * An installment is PAID only when both the EMI and any penalty are cleared.
     * An overdue installment stays OVERDUE until then - a part payment does not
     * downgrade it to PARTIALLY_PAID.
     */
    private void applyStatus(LoanInstallment installment) {

        if (installment.getTotalOutstanding() == 0L) {
            installment.setStatus(InstallmentStatus.PAID);
            installment.setPaidDate(LocalDate.now());
            return;
        }

        if (installment.getStatus() == InstallmentStatus.OVERDUE) {
            return;
        }

        installment.setStatus(InstallmentStatus.PARTIALLY_PAID);
    }

    /**
     * Unlike loan and application numbers this does not use a database sequence,
     * because no repayment sequence exists in the schema.
     */
    private String generateRepaymentReference() {
        return String.format(
                "RPY%d%s",
                LocalDate.now().getYear(),
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase()
        );
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
