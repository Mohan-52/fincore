package com.fincore.accounts.entity;

import com.fincore.accounts.constants.BeneficiaryStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "beneficiaries",
        indexes = {
                @Index(name = "idx_beneficiary_customer", columnList = "customer_id"),
                @Index(name = "idx_beneficiary_account", columnList = "account_id")
        }
)
@Data
@EqualsAndHashCode(callSuper = true)
public class Beneficiary extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId; // beneficiary owner

    @Column(name = "account_id", nullable = false)
    private Long accountId; // source account

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String bankName;

    @Column(nullable = false, length = 20)
    private String accountNumber;

    @Column(nullable = false, length = 11)
    private String ifscCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryStatus status;

    private LocalDateTime verifiedAt;
}