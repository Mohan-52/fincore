package com.fincore.loans.service;

import com.fincore.loans.constants.RiskLevel;

public interface ICreditRiskService {
    Integer getCreditScore(Long customerId);
    RiskLevel determineRiskLevel(Integer creditScore);
}
