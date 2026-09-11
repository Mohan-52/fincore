package com.fincore.loans.constants;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The loan lifecycle, in one place.
 *
 * <pre>
 *   APPROVED -> DISBURSED -> ACTIVE -> CLOSED
 *                            ACTIVE -> OVERDUE -> ACTIVE
 *                            ACTIVE -> FORECLOSED
 *                            OVERDUE -> CLOSED
 * </pre>
 *
 * <p>CLOSED and FORECLOSED are terminal. This table is the single source of truth:
 * {@code Loan.transitionTo} consults it, so an invalid transition cannot be written
 * from anywhere in the service layer.
 */
public final class LoanStatusTransitions {

    private static final Map<LoanStatus, Set<LoanStatus>> ALLOWED = buildAllowed();

    private LoanStatusTransitions() {
    }

    public static boolean isAllowed(LoanStatus from, LoanStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return allowedTargets(from).contains(to);
    }

    public static Set<LoanStatus> allowedTargets(LoanStatus from) {
        return ALLOWED.getOrDefault(from, Set.of());
    }

    /** A loan in a terminal status can never transition again. */
    public static boolean isTerminal(LoanStatus status) {
        return allowedTargets(status).isEmpty();
    }

    private static Map<LoanStatus, Set<LoanStatus>> buildAllowed() {

        Map<LoanStatus, Set<LoanStatus>> allowed = new EnumMap<>(LoanStatus.class);

        allowed.put(LoanStatus.APPROVED, EnumSet.of(LoanStatus.DISBURSED));
        allowed.put(LoanStatus.DISBURSED, EnumSet.of(LoanStatus.ACTIVE));
        allowed.put(LoanStatus.ACTIVE, EnumSet.of(
                LoanStatus.CLOSED,
                LoanStatus.OVERDUE,
                LoanStatus.FORECLOSED
        ));
        allowed.put(LoanStatus.OVERDUE, EnumSet.of(
                LoanStatus.ACTIVE,
                LoanStatus.CLOSED
        ));
        allowed.put(LoanStatus.CLOSED, EnumSet.noneOf(LoanStatus.class));
        allowed.put(LoanStatus.FORECLOSED, EnumSet.noneOf(LoanStatus.class));

        return Collections.unmodifiableMap(allowed);
    }
}
