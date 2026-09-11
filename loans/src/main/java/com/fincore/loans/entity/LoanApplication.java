package com.fincore.loans.entity;

import com.fincore.loans.constants.EmploymentType;
import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.LoanApplicationStatusTransitions;
import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;
import com.fincore.loans.exception.InvalidLoanApplicationStatusTransitionException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoanApplication extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String applicationNumber;

    private Long customerId;

    private Long accountId;

    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private LoanType loanType;

    private Long requestedAmount;

    private Integer tenureMonths;

    private String purpose;

    private Long monthlyIncome;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    private Integer creditScore;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private LoanApplicationStatus status;

    private LocalDateTime appliedAt;

    @Setter(AccessLevel.NONE)
    private LocalDateTime reviewedAt;

    /** Why the application was declined. Null unless the status is REJECTED. */
    @Column(length = 500)
    @Setter(AccessLevel.NONE)
    private String rejectionReason;

    /**
     * The only way to change an application's status.
     *
     * <p>There is deliberately no {@code setStatus}: every change goes through here
     * and is checked against {@link LoanApplicationStatusTransitions}. Because
     * APPROVED and REJECTED are terminal, this is what stops an approval after a
     * rejection and a rejection after an approval.
     *
     * @throws InvalidLoanApplicationStatusTransitionException if not allowed
     */
    public void transitionTo(LoanApplicationStatus target) {

        if (target == null) {
            throw new IllegalArgumentException(
                    "Target status must not be null for application " + applicationNumber
            );
        }

        if (!LoanApplicationStatusTransitions.isAllowed(this.status, target)) {
            throw new InvalidLoanApplicationStatusTransitionException(
                    applicationNumber, this.status, target
            );
        }

        this.status = target;

        if (target == LoanApplicationStatus.APPROVED
                || target == LoanApplicationStatus.REJECTED) {
            this.reviewedAt = LocalDateTime.now();
        }
    }

    /** Records the approval decision. */
    public void approve() {
        transitionTo(LoanApplicationStatus.APPROVED);
    }

    /**
     * Records the rejection decision together with its reason. Who decided is
     * captured by the auditing fields on {@link BaseEntity}.
     */
    public void reject(String reason) {
        transitionTo(LoanApplicationStatus.REJECTED);
        this.rejectionReason = reason;
    }
}