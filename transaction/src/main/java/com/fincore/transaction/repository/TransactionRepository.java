package com.fincore.transaction.repository;

import com.fincore.transaction.constants.TransactionStatus;
import com.fincore.transaction.constants.TransactionType;
import com.fincore.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionReference(
            String transactionReference
    );

    Optional<Transaction> findByIdempotencyKey(
            String idempotencyKey
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.sourceAccountId = :accountId
          AND t.transactionType = :transactionType
          AND t.status = :status
          AND t.createdAt >= :startOfDay
          AND t.createdAt < :endOfDay
        """)

    Long getTransactionAmountForPeriod(
            @Param("accountId") Long accountId,
            @Param("transactionType")TransactionType transactionType,
            @Param("status")TransactionStatus status,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
            );

    Page<Transaction> findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
            Long sourceAccountId,
            Long destinationAccountId,
            Pageable pageable
    );
}
