package com.fincore.loans.repository;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.entity.LoanInstallment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LoanInstallmentRepository extends JpaRepository<LoanInstallment, Long> {
    @Query("""
    SELECT COUNT(li)
    FROM LoanInstallment li
    JOIN Loan l ON l.id = li.loanId
    WHERE l.customerId = :customerId
      AND li.status = :status
    """)
    long countByCustomerIdAndStatus(
            @Param("customerId") Long customerId,
            @Param("status") InstallmentStatus status
    );

    /**
     * Loads an installment for update, holding a row lock until the transaction
     * commits, so two concurrent repayments against the same installment serialise
     * instead of both reading the same outstanding amount.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select li from LoanInstallment li where li.id = :id")
    Optional<LoanInstallment> findByIdForUpdate(@Param("id") Long id);

    /**
     * Ids of installments that are due or past due and not yet fully paid, on loans
     * that are still collectable. Returns ids rather than entities so the scheduler
     * can process each one in its own transaction instead of holding a single long
     * transaction across the whole batch.
     */
    @Query("""
    SELECT li.id
    FROM LoanInstallment li
    JOIN Loan l ON l.id = li.loanId
    WHERE li.dueDate <= :today
      AND li.status <> :paidStatus
      AND l.status IN :loanStatuses
    ORDER BY li.dueDate ASC, li.id ASC
    """)
    List<Long> findDueInstallmentIds(
            @Param("today") LocalDate today,
            @Param("paidStatus") InstallmentStatus paidStatus,
            @Param("loanStatuses") Collection<LoanStatus> loanStatuses
    );

    /** Total installments scheduled for a loan. */
    long countByLoanId(Long loanId);

    /** Installments of a loan not in the given status; zero means all are in it. */
    long countByLoanIdAndStatusNot(Long loanId, InstallmentStatus status);

    /** Installments of a loan in the given status. */
    long countByLoanIdAndStatus(Long loanId, InstallmentStatus status);

    Page<LoanInstallment> findByLoanId(Long loanId, Pageable pageable);

    /** Earliest unpaid installment, used for the next-due figures on the summary. */
    Optional<LoanInstallment> findFirstByLoanIdAndStatusNotOrderByDueDateAscInstallmentNumberAsc(
            Long loanId, InstallmentStatus status
    );

    @Query("SELECT COALESCE(SUM(COALESCE(li.penaltyAmount, 0)), 0) "
            + "FROM LoanInstallment li WHERE li.loanId = :loanId")
    long sumPenaltyCharged(@Param("loanId") Long loanId);

    @Query("SELECT COALESCE(SUM(COALESCE(li.penaltyAmount, 0) "
            + "- COALESCE(li.penaltyPaidAmount, 0)), 0) "
            + "FROM LoanInstallment li WHERE li.loanId = :loanId")
    long sumPenaltyOutstanding(@Param("loanId") Long loanId);
}
