package com.fincore.loans.service.impl;

import com.fincore.loans.constants.LoanType;
import com.fincore.loans.constants.RiskLevel;
import com.fincore.loans.service.IInterestRateService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

@Service
public class InterestRateServiceImpl implements IInterestRateService {

    private static final int RATE_SCALE = 2;

    private static final Map<LoanType, Map<RiskLevel, BigDecimal>> INTEREST_RATES =
            buildInterestRates();

    @Override
    public BigDecimal determineInterestRate(LoanType loanType, RiskLevel riskLevel) {

        if (loanType == null || riskLevel == null) {
            throw new IllegalArgumentException(
                    "Loan type and risk level are required to determine the interest rate"
            );
        }

        BigDecimal rate = INTEREST_RATES
                .getOrDefault(loanType, Map.of())
                .get(riskLevel);

        if (rate == null) {
            throw new IllegalStateException(
                    "No interest rate configured for loan type: " + loanType
                            + " and risk level: " + riskLevel
            );
        }

        return rate;
    }

    private static Map<LoanType, Map<RiskLevel, BigDecimal>> buildInterestRates() {

        Map<LoanType, Map<RiskLevel, BigDecimal>> rates =
                new EnumMap<>(LoanType.class);

        rates.put(LoanType.PERSONAL, ratesFor("11", "12", "14"));
        rates.put(LoanType.VEHICLE, ratesFor("9", "10", "12"));
        rates.put(LoanType.HOME, ratesFor("7", "8", "10"));
        rates.put(LoanType.EDUCATION, ratesFor("6", "7", "9"));

        return rates;
    }

    private static Map<RiskLevel, BigDecimal> ratesFor(String low, String medium, String high) {

        Map<RiskLevel, BigDecimal> rates = new EnumMap<>(RiskLevel.class);

        rates.put(RiskLevel.LOW, rate(low));
        rates.put(RiskLevel.MEDIUM, rate(medium));
        rates.put(RiskLevel.HIGH, rate(high));

        return rates;
    }

    private static BigDecimal rate(String value) {
        return new BigDecimal(value).setScale(RATE_SCALE);
    }
}
