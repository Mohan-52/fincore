package com.fincore.loans.entity;

import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.LoanStatusTransitions;
import com.fincore.loans.constants.LoanType;
import com.fincore.loans.exception.InvalidLoanStatusTransitionException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Loan extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String loanNumber;

    private Long applicationId;

    private Long customerId;

    private Long accountId;

    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private LoanType loanType;

    private Long principalAmount;

    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate;

    private Integer tenureMonths;

    private Long emiAmount;

    private Long totalPayableAmount;

    private Long outstandingAmount;

    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private LoanStatus status;

    private LocalDate approvedDate;

    @Setter(AccessLevel.NONE)
    private LocalDate disbursedDate;

    @Setter(AccessLevel.NONE)
    private LocalDate closedDate;

    /**
     * The only way to change a loan's status.
     *
     * <p>There is deliberately no {@code setStatus}: every change goes through this
     * method, which rejects anything the lifecycle in {@link LoanStatusTransitions}
     * does not permit. The lifecycle dates are owned by the transition rather than
     * set by callers, so they cannot disagree with the status.
     *
     * <p>Callers should go through {@code ILoanStatusService}, which decides
     * <em>when</em> a transition happens; this only enforces whether it is legal.
     *
     * @throws InvalidLoanStatusTransitionException if the transition is not allowed
     */
    public void transitionTo(LoanStatus target) {

        if (target == null) {
            throw new IllegalArgumentException(
                    "Target status must not be null for loan " + loanNumber
            );
        }

        if (!LoanStatusTransitions.isAllowed(this.status, target)) {
            throw new InvalidLoanStatusTransitionException(loanNumber, this.status, target);
        }

        this.status = target;

        switch (target) {
            case DISBURSED -> this.disbursedDate = LocalDate.now();
            case CLOSED, FORECLOSED -> this.closedDate = LocalDate.now();
            default -> {
                // ACTIVE and OVERDUE carry no lifecycle date of their own.
            }
        }
    }
}