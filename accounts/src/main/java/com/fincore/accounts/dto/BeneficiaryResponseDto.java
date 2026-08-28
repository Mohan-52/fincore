package com.fincore.accounts.dto;

import com.fincore.accounts.constants.BeneficiaryStatus;

public record BeneficiaryResponseDto(
        Long beneficiaryId,
        String accountNumber,
        String bankName,
        String ifscCode,
        String name,
        BeneficiaryStatus status
) {}
