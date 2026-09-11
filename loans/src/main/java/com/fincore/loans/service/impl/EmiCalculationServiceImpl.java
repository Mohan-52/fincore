package com.fincore.loans.service.impl;

import com.fincore.loans.dto.LoanAmounts;
import com.fincore.loans.service.IEmiCalculationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Reducing-balance EMI and total-payable calculation.
 *
 * <p>EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
 *
 * <p>where {@code r} is the monthly rate as a fraction (annual percentage / 1200)
 * and {@code n} is the tenure in months. For a zero-interest loan the denominator
 * collapses to zero, so that case is handled separately as {@code P / n}.
 *
 * <p>All arithmetic is done with {@link BigDecimal}; no double/float is used at
 * any point. Intermediate steps carry {@link MathContext#DECIMAL128} precision and
 * only amounts that are actually paid are rounded, to whole minor units.
 *
 * <p>Because the EMI is rounded, a schedule of {@code n} identical EMIs would not
 * clear the principal exactly. The total payable is therefore derived by walking
 * the schedule, with the final installment absorbing the residual. This class owns
 * the per-month rounding convention; schedule generation must reuse it rather than
 * re-deriving the amounts, otherwise the two will drift apart.
 */
@Service
public class EmiCalculationServiceImpl implements IEmiCalculationService {

    /** Converts an annual percentage into a monthly fraction: / 100 for percent, / 12 for months. */
    private static final BigDecimal MONTHLY_RATE_DIVISOR = BigDecimal.valueOf(1200);

    /** Precision for intermediate steps; amounts are rounded to minor units. */
    private static final MathContext MC = MathContext.DECIMAL128;

    @Override
    public Long calculateEmi(Long principalAmount,
                             BigDecimal annualInterestRate,
                             Integer tenureMonths) {

        validate(principalAmount, annualInterestRate, tenureMonths);

        BigDecimal principal = BigDecimal.valueOf(principalAmount);
        BigDecimal tenure = BigDecimal.valueOf(tenureMonths);

        if (annualInterestRate.signum() == 0) {
            return toMinorUnits(principal.divide(tenure, MC));
        }

        BigDecimal monthlyRate = monthlyRate(annualInterestRate);

        // (1 + r)^n
        BigDecimal growthFactor =
                BigDecimal.ONE.add(monthlyRate).pow(tenureMonths, MC);

        BigDecimal numerator =
                principal.multiply(monthlyRate, MC).multiply(growthFactor, MC);

        BigDecimal denominator =
                growthFactor.subtract(BigDecimal.ONE);

        return toMinorUnits(numerator.divide(denominator, MC));
    }

    @Override
    public LoanAmounts calculateLoanAmounts(Long principalAmount,
                                            BigDecimal annualInterestRate,
                                            Integer tenureMonths) {

        long emiAmount = calculateEmi(principalAmount, annualInterestRate, tenureMonths);

        BigDecimal monthlyRate = monthlyRate(annualInterestRate);

        long outstandingPrincipal = principalAmount;
        long totalPayableAmount = 0L;

        // Every installment except the last one is a flat EMI.
        for (int month = 1; month < tenureMonths; month++) {

            long interestComponent = interestOn(outstandingPrincipal, monthlyRate);

            outstandingPrincipal -= (emiAmount - interestComponent);
            totalPayableAmount += emiAmount;
        }

        // The last installment clears whatever principal is left, plus its interest,
        // so the schedule reconciles exactly instead of leaving a rounding residual.
        long finalInstallmentAmount =
                outstandingPrincipal + interestOn(outstandingPrincipal, monthlyRate);

        totalPayableAmount += finalInstallmentAmount;

        return new LoanAmounts(
                emiAmount,
                totalPayableAmount,
                finalInstallmentAmount
        );
    }

    /** Interest accrued for one month on the given outstanding principal, in minor units. */
    private long interestOn(long outstandingPrincipal, BigDecimal monthlyRate) {

        if (monthlyRate.signum() == 0) {
            return 0L;
        }

        return toMinorUnits(
                BigDecimal.valueOf(outstandingPrincipal).multiply(monthlyRate, MC)
        );
    }

    private BigDecimal monthlyRate(BigDecimal annualInterestRate) {

        if (annualInterestRate.signum() == 0) {
            return BigDecimal.ZERO;
        }

        return annualInterestRate.divide(MONTHLY_RATE_DIVISOR, MC);
    }

    private void validate(Long principalAmount,
                          BigDecimal annualInterestRate,
                          Integer tenureMonths) {

        if (principalAmount == null || principalAmount <= 0) {
            throw new IllegalArgumentException(
                    "Principal amount must be a positive value"
            );
        }

        if (annualInterestRate == null || annualInterestRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Annual interest rate must not be negative"
            );
        }

        if (tenureMonths == null || tenureMonths <= 0) {
            throw new IllegalArgumentException(
                    "Tenure months must be a positive value"
            );
        }
    }

    private Long toMinorUnits(BigDecimal amount) {
        return amount.setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}
