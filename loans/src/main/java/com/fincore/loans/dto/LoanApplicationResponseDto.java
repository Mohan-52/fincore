package com.fincore.loans.dto;

import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;

import java.time.LocalDateTime;

public record LoanApplicationResponseDto(
        String loanApplicationNumber,
    LoanType loanType,
    Long amount,
    int tenure,
    Long income,
    int creditScore,
    RiskLevel riskLevel,
    LoanApplicationStatus status,
    LocalDateTime appliedDate
) {}
