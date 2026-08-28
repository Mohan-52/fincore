package com.fincore.accounts.service;


import com.fincore.accounts.constants.BeneficiaryStatus;
import com.fincore.accounts.dto.BeneficiaryResponseDto;
import com.fincore.accounts.dto.CreateBeneficiaryDto;
import com.fincore.accounts.entity.Beneficiary;

import java.util.List;

public interface IBeneficiaryService {
    Beneficiary addBeneficiary(String accountNumber, CreateBeneficiaryDto request);
    List<BeneficiaryResponseDto> getBeneficiaries(String accountNumber);
    BeneficiaryResponseDto getBeneficiariesById(Long id);
    Beneficiary updateBeneficiaryStatus(Long beneficiaryId, BeneficiaryStatus beneficiaryStatus);
}
