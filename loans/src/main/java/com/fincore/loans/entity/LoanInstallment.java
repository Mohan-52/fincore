package com.fincore.loans.entity;

import com.fincore.loans.constants.InstallmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "loan_installments")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoanInstallment extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long loanId;

    private Integer installmentNumber;

    private LocalDate dueDate;

    private Long principalAmount;

    private Long interestAmount;

    private Long emiAmount;

    private Long paidAmount;

    private Long outstandingAmount;

    /** Total penalty charged on this installment. */
    private Long penaltyAmount;

    /**
     * Penalty already collected. Kept separate from {@code paidAmount}, which tracks
     * only EMI (principal + interest), so the interest-before-principal split stays
     * correct when a payment also settles penalty.
     */
    private Long penaltyPaidAmount;

    @Enumerated(EnumType.STRING)
    private InstallmentStatus status;

    private LocalDate paidDate;

    /** Penalty charged but not yet collected. */
    @Transient
    public long getPenaltyOutstanding() {
        return zeroIfNull(penaltyAmount) - zeroIfNull(penaltyPaidAmount);
    }

    /**
     * Everything still owed on this installment: the remaining EMI plus any
     * uncollected penalty. This is the amount that must be settled for the
     * installment to reach PAID.
     */
    @Transient
    public long getTotalOutstanding() {
        return zeroIfNull(outstandingAmount) + getPenaltyOutstanding();
    }

    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}