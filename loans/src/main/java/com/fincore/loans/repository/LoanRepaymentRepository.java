package com.fincore.loans.repository;

import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.constants.RepaymentStatus;
import com.fincore.loans.entity.LoanRepayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface LoanRepaymentRepository extends JpaRepository<LoanRepayment, Long> {

    /**
     * Whether this installment has already been auto-debited on the given date.
     * Makes a same-day re-run of the scheduler a no-op instead of a second charge.
     */
    boolean existsByInstallmentIdAndPaymentModeAndPaymentDate(
            Long installmentId,
            PaymentMode paymentMode,
            LocalDate paymentDate
    );

    @Query("SELECT COALESCE(SUM(lr.amount), 0) FROM LoanRepayment lr "
            + "WHERE lr.loanId = :loanId AND lr.status = :status")
    long sumAmountByLoanIdAndStatus(@Param("loanId") Long loanId,
                                    @Param("status") RepaymentStatus status);
}
