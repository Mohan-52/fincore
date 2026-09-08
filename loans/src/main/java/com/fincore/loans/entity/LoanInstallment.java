package com.fincore.loans.entity;

import com.fincore.loans.constants.InstallmentStatus;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "loan_installments")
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

    private Long penaltyAmount;

    @Enumerated(EnumType.STRING)
    private InstallmentStatus status;

    private LocalDate paidDate;

}