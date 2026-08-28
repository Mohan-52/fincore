package com.fincore.accounts.mapper;

import com.fincore.accounts.constants.BeneficiaryStatus;
import com.fincore.accounts.dto.BeneficiaryResponseDto;
import com.fincore.accounts.dto.CreateBeneficiaryDto;
import com.fincore.accounts.entity.Beneficiary;

public class BeneficiaryMapper {
    public static Beneficiary mapToBeneficiary(CreateBeneficiaryDto request, Long accountId, Long customerId,Beneficiary beneficiary){
        beneficiary.setCustomerId(customerId);
        beneficiary.setAccountId(accountId);
        beneficiary.setName(request.name());
        beneficiary.setBankName(request.bankName());
        beneficiary.setAccountNumber(request.accountNumber());
        beneficiary.setIfscCode(request.ifscCode());
        beneficiary.setStatus(BeneficiaryStatus.PENDING);

        return beneficiary;
    }

    public static BeneficiaryResponseDto mapToDto(Beneficiary beneficiary){
        BeneficiaryResponseDto response=new BeneficiaryResponseDto(
                beneficiary.getId(),
                beneficiary.getAccountNumber(),
                beneficiary.getBankName(),
                beneficiary.getIfscCode(),
                beneficiary.getName(),
                beneficiary.getStatus()

        );

        return response;
    }
}
