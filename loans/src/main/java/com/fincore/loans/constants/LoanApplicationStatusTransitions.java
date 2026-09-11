package com.fincore.loans.constants;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The loan application lifecycle, in one place.
 *
 * <pre>
 *   PENDING      -> UNDER_REVIEW | APPROVED | REJECTED
 *   UNDER_REVIEW -> APPROVED | REJECTED
 * </pre>
 *
 * <p>APPROVED and REJECTED are terminal, which is what prevents an approval after a
 * rejection and a rejection after an approval.
 *
 * <p>PENDING and UNDER_REVIEW are both "not yet decided"; an application may be
 * decided from either. Today {@code applyForLoan} opens applications directly in
 * UNDER_REVIEW, so PENDING is reserved rather than used.
 */
public final class LoanApplicationStatusTransitions {

    private static final Map<LoanApplicationStatus, Set<LoanApplicationStatus>> ALLOWED =
            buildAllowed();

    private LoanApplicationStatusTransitions() {
    }

    public static boolean isAllowed(LoanApplicationStatus from, LoanApplicationStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return allowedTargets(from).contains(to);
    }

    public static Set<LoanApplicationStatus> allowedTargets(LoanApplicationStatus from) {
        return ALLOWED.getOrDefault(from, Set.of());
    }

    /** Whether the application is still open to an approve or reject decision. */
    public static boolean isDecidable(LoanApplicationStatus status) {
        return allowedTargets(status).contains(LoanApplicationStatus.APPROVED);
    }

    private static Map<LoanApplicationStatus, Set<LoanApplicationStatus>> buildAllowed() {

        Map<LoanApplicationStatus, Set<LoanApplicationStatus>> allowed =
                new EnumMap<>(LoanApplicationStatus.class);

        allowed.put(LoanApplicationStatus.PENDING, EnumSet.of(
                LoanApplicationStatus.UNDER_REVIEW,
                LoanApplicationStatus.APPROVED,
                LoanApplicationStatus.REJECTED
        ));
        allowed.put(LoanApplicationStatus.UNDER_REVIEW, EnumSet.of(
                LoanApplicationStatus.APPROVED,
                LoanApplicationStatus.REJECTED
        ));
        allowed.put(LoanApplicationStatus.APPROVED,
                EnumSet.noneOf(LoanApplicationStatus.class));
        allowed.put(LoanApplicationStatus.REJECTED,
                EnumSet.noneOf(LoanApplicationStatus.class));

        return Collections.unmodifiableMap(allowed);
    }
}
