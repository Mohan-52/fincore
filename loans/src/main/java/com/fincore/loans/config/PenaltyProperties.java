package com.fincore.loans.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Late-payment penalty policy, bound from {@code fincore.loans.penalty.*}.
 *
 * <p>Project-specific rule, not a real banking charge.
 *
 * @param percentage percent of the overdue installment amount charged as penalty,
 *                   e.g. 2.00 for 2%. Defaults to 2.00 when unset.
 */
@ConfigurationProperties(prefix = "fincore.loans.penalty")
public record PenaltyProperties(BigDecimal percentage) {

    private static final BigDecimal DEFAULT_PERCENTAGE = new BigDecimal("2.00");

    public PenaltyProperties {
        if (percentage == null) {
            percentage = DEFAULT_PERCENTAGE;
        }

        if (percentage.signum() < 0) {
            throw new IllegalArgumentException(
                    "fincore.loans.penalty.percentage must not be negative but was "
                            + percentage
            );
        }
    }
}
