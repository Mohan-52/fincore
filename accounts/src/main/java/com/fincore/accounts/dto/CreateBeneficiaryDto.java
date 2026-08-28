package com.fincore.accounts.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBeneficiaryDto(
        @NotBlank
        String name,
        @NotBlank
        String bankName,
        @NotBlank
        String accountNumber,
        @NotBlank
        String ifscCode
) {}
