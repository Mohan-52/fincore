package com.fincore.accounts.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "transaction_limits")
@EqualsAndHashCode(callSuper = true)
@Data
public class TransactionLimit extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false, unique = true)
    private Long accountId;

    @Column(name = "daily_transfer_limit", nullable = false)
    private Long dailyTransferLimit;

    @Column(name = "per_transaction_limit", nullable = false)
    private Long perTransactionLimit;

    @Column(name = "daily_withdrawal_limit", nullable = false)
    private Long dailyWithdrawalLimit;

    @Column(name = "daily_deposit_limit", nullable = false)
    private Long dailyDepositLimit;
}