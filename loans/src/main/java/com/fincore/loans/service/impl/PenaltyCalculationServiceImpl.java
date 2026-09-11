package com.fincore.loans.service.impl;

import com.fincore.loans.config.PenaltyProperties;
import com.fincore.loans.service.IPenaltyCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Percentage-based late-payment penalty.
 *
 * <p>The rate comes from {@link PenaltyProperties} rather than a literal in the
 * collection logic, so changing the policy is a configuration change. The whole
 * calculation lives here and nowhere else: callers decide <em>when</em> a penalty
 * is charged, this decides <em>how much</em>.
 *
 * <p>Charged on the unpaid EMI only, never on penalty already outstanding, so
 * penalties cannot compound.
 */
@Service
@RequiredArgsConstructor
public class PenaltyCalculationServiceImpl implements IPenaltyCalculationService {

    private final PenaltyProperties penaltyProperties;

    @Override
    public Long calculatePenalty(Long overdueAmount) {

        if (overdueAmount == null || overdueAmount <= 0) {
            return 0L;
        }

        return BigDecimal.valueOf(overdueAmount)
                .multiply(penaltyProperties.percentage())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
