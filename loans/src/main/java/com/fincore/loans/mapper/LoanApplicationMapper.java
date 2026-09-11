package com.fincore.loans.mapper;

import com.fincore.loans.dto.LoanApplicationResponseDto;
import com.fincore.loans.entity.LoanApplication;

public class LoanApplicationMapper {
    public static LoanApplicationResponseDto mapToDto(LoanApplication request){
        return new LoanApplicationResponseDto(
                request.getApplicationNumber(),
                request.getAccountNumber(),
                request.getLoanType(),
                request.getRequestedAmount(),
                request.getTenureMonths(),
                request.getMonthlyIncome(),
                request.getCreditScore(),
                request.getRiskLevel(),
                request.getStatus(),
                request.getAppliedAt(),
                request.getReviewedAt(),
                request.getRejectionReason()
        );
    }
}
