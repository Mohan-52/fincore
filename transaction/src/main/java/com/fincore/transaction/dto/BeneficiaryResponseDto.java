package com.fincore.transaction.dto;

import com.fincore.transaction.constants.BeneficiaryStatus;

public record BeneficiaryResponseDto(
        Long beneficiaryId,
        String accountNumber,
        String bankName,
        String ifscCode,
        String name,
        BeneficiaryStatus status
) {}
