package com.fincore.loans.repository;

import com.fincore.loans.entity.LoanRepayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepaymentRepository extends JpaRepository<LoanRepayment, Long> {
}
