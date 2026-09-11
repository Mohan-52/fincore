package com.fincore.loans.repository;

import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.entity.Loan;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Long countByCustomerIdAndStatus(Long customerId, LoanStatus status);

    @Query(value = "SELECT nextval('loan_num_seq')",nativeQuery = true)
    Long getNextLoanSequence();

    /**
     * Loads a loan for update, holding a row lock until the transaction commits.
     * Used by disbursement so two concurrent requests cannot both observe the loan
     * as APPROVED and credit the account twice.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.loanNumber = :loanNumber")
    Optional<Loan> findByLoanNumberForUpdate(@Param("loanNumber") String loanNumber);

    Optional<Loan> findByLoanNumber(String loanNumber);

    List<Loan> findByAccountNumberOrderByIdDesc(String accountNumber);
}
