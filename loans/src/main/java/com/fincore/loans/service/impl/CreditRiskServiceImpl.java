package com.fincore.loans.service.impl;

import com.fincore.loans.constants.InstallmentStatus;
import com.fincore.loans.constants.LoanStatus;
import com.fincore.loans.constants.RiskLevel;
import com.fincore.loans.entity.LoanInstallment;
import com.fincore.loans.repository.LoanInstallmentRepository;
import com.fincore.loans.repository.LoanRepository;
import com.fincore.loans.service.ICreditRiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditRiskServiceImpl implements ICreditRiskService {



        private final LoanRepository loanRepository;
        private final LoanInstallmentRepository loanInstallmentRepository;

        @Override
        public Integer getCreditScore(Long customerId) {

            int score = 700;

            long closedLoans =
                    loanRepository.countByCustomerIdAndStatus(
                            customerId,
                            LoanStatus.CLOSED
                    );

            long overdueInstallments =
                    loanInstallmentRepository.countByCustomerIdAndStatus(
                            customerId,
                            InstallmentStatus.OVERDUE
                    );

            // Successfully completed loans
            score += (int) Math.min(closedLoans * 30, 50);

            // Overdue installments
            score -= (int) Math.min(overdueInstallments * 30, 150);

            // Keep score within 300 - 850
            score = Math.max(300, Math.min(score, 850));

            return score;
        }

        @Override
        public RiskLevel determineRiskLevel(Integer creditScore) {

            if (creditScore >= 700) {
                return RiskLevel.LOW;
            }

        if (creditScore >= 600) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.HIGH;
    }
}

