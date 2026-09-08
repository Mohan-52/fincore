package com.fincore.loans.dto;

public record EligibilityResult(
        boolean eligible,
        String reason
) {}
