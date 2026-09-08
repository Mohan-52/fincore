package com.fincore.loans.entity;

import com.fincore.loans.constants.EmploymentType;
import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private LoanApplicationStatus status;

    private LocalDateTime appliedAt;

    private LocalDateTime reviewedAt;

}