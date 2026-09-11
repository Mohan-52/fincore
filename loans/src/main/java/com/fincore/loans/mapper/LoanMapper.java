package com.fincore.loans.mapper;

import com.fincore.loans.dto.LoanInstallmentResponseDto;
import com.fincore.loans.dto.LoanResponseDto;
import com.fincore.loans.entity.Loan;
import com.fincore.loans.entity.LoanInstallment;

public class LoanMapper {

    private LoanMapper() {
    }

    public static LoanResponseDto mapToDto(Loan loan) {
        return new LoanResponseDto(
                loan.getLoanNumber(),
                loan.getAccountNumber(),
                loan.getCustomerId(),
                loan.getLoanType(),
                loan.getStatus(),
                loan.getPrincipalAmount(),
                loan.getInterestRate(),
                loan.getTenureMonths(),
                loan.getEmiAmount(),
                loan.getTotalPayableAmount(),
                loan.getOutstandingAmount(),
                loan.getApprovedDate(),
                loan.getDisbursedDate(),
                loan.getClosedDate()
        );
    }

    public static LoanInstallmentResponseDto mapToDto(LoanInstallment installment) {
        return new LoanInstallmentResponseDto(
                installment.getId(),
                installment.getInstallmentNumber(),
                installment.getDueDate(),
                installment.getPrincipalAmount(),
                installment.getInterestAmount(),
                installment.getEmiAmount(),
                installment.getPaidAmount(),
                installment.getOutstandingAmount(),
                installment.getPenaltyAmount(),
                installment.getPenaltyPaidAmount(),
                installment.getPenaltyOutstanding(),
                installment.getTotalOutstanding(),
                installment.getStatus(),
                installment.getPaidDate()
        );
    }
}
