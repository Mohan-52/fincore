package com.fincore.loans.entity;

import com.fincore.loans.constants.PaymentMode;
import com.fincore.loans.constants.RepaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "loan_repayments")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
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

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode;

    private String transactionReference;

}