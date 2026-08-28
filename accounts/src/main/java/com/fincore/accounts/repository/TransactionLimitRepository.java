package com.fincore.accounts.repository;

import com.fincore.accounts.entity.TransactionLimit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionLimitRepository extends JpaRepository<TransactionLimit, Long> {
    Optional<TransactionLimit> findByAccountId(Long accountId);
}
