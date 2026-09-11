package com.fincore.loans.dto;

import jakarta.validation.constraints.Size;

/**
 * Optional body for a rejection. When omitted the application is still rejected,
 * with a default reason recorded.
 */
public record LoanRejectionRequestDto(

        @Size(max = 500)
        String reason
) {}
