package com.fincore.accounts.repository;

import com.fincore.accounts.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByAccountId(Long accountId);
    boolean existsByAccountIdAndAccountNumberAndIfscCode(Long accountId,String accountNumber, String ifscCode);
}
