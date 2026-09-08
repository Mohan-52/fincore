package com.fincore.loans.entity;

import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.LoanType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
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
    private LoanStatus status;

    private LocalDate approvedDate;

    private LocalDate disbursedDate;

    private LocalDate closedDate;

}