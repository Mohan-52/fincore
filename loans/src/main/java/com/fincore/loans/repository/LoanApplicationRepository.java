package com.fincore.loans.repository;

import com.fincore.loans.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    @Query(
            value = "SELECT nextval('loan_application_num_seq')",
            nativeQuery = true
    )
    Long getNextLoanApplicationSequence();

    Optional<LoanApplication> findByApplicationNumber(String applicationNum);

    List<LoanApplication> findByCustomerId(Long id);

    List<LoanApplication> findByAccountNumberOrderByIdDesc(String accountNumber);
}
