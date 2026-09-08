package com.fincore.loans.entity;

import com.fincore.loans.constants.RepaymentStatus;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "loan_repayments")
public class LoanRepayment extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String repaymentReference;

    private Long loanId;

    private Long installmentId;

    private Long amount;

    private Long penaltyAmount;

    private Long principalComponent;

    private Long interestComponent;

    @Enumerated(EnumType.STRING)
    private RepaymentStatus status;

    private LocalDate paymentDate;

    private ParameterMode paymentMode;

    private String transactionReference;

}