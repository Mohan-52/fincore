package com.fincore.loans.constants;

/** Result of one automatic EMI collection attempt. */
public enum AutoDebitOutcome {

    /** Full outstanding EMI was debited and the installment is now PAID. */
    COLLECTED,

    /** Account could not fund the full EMI; installment marked OVERDUE, nothing debited. */
    INSUFFICIENT_FUNDS,

    /** Linked account is not active; installment marked OVERDUE, nothing debited. */
    ACCOUNT_NOT_ACTIVE,

    /** Already auto-debited today, or no longer collectable; nothing done. */
    SKIPPED,

    /** Unexpected failure; the transaction was rolled back. */
    FAILED
}
