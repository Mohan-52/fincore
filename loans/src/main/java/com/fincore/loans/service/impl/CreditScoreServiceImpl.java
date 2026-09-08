package com.fincore.loans.service.impl;

import com.fincore.loans.service.ICreditScoreService;

public class CreditScoreServiceImpl implements ICreditScoreService {

    @Override
    public Integer getCreditScore(Long customerId) {
        return 720;
    }
}
