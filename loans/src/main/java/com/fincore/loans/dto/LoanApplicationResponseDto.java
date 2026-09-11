package com.fincore.loans.dto;

import com.fincore.loans.constants.LoanApplicationStatus;
import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;

import java.time.LocalDateTime;

public record LoanApplicationResponseDto(
        String loanApplicationNumber,
        String accountNumber,
        LoanType loanType,
        Long amount,
        Integer tenure,
        Long income,
        Integer creditScore,
        RiskLevel riskLevel,
        LoanApplicationStatus status,
        LocalDateTime appliedDate,
        LocalDateTime reviewedDate,
        String rejectionReason
) {}
