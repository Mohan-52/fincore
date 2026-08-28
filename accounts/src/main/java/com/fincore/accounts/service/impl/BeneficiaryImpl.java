package com.fincore.accounts.service.impl;

import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.constants.BeneficiaryStatus;
import com.fincore.accounts.dto.BeneficiaryResponseDto;
import com.fincore.accounts.dto.CreateBeneficiaryDto;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Beneficiary;
import com.fincore.accounts.exception.InvalidOperationException;
import com.fincore.accounts.exception.ResourceAlreadyExistsException;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.BeneficiaryMapper;
import com.fincore.accounts.repository.AccountsRepository;
import com.fincore.accounts.repository.BeneficiaryRepository;
import com.fincore.accounts.service.IBeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryImpl implements IBeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final AccountsRepository accountsRepository;

    @Override
    public Beneficiary addBeneficiary(String accountNumber, CreateBeneficiaryDto request) {
        Accounts account=accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Accounts", "account number", accountNumber));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidOperationException(
                    "Beneficiary cannot be added because the account is "
                            + account.getStatus()
            );
        }


        if(beneficiaryRepository.existsByAccountIdAndAccountNumberAndIfscCode(account.getId(), request.accountNumber(), request.ifscCode())){
            throw new ResourceAlreadyExistsException(
                    "You have already added the beneficiary"
            );
        }

        Beneficiary beneficiary= BeneficiaryMapper.mapToBeneficiary(request, account.getId(), account.getCustomerId(), new Beneficiary());
        return beneficiaryRepository.save(beneficiary);
    }

    @Override
    public List<BeneficiaryResponseDto> getBeneficiaries(String accountNumber) {
        Accounts account=accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Accounts", "account number", accountNumber));
        return beneficiaryRepository.findByAccountId(account.getId())
                .stream().map(BeneficiaryMapper::mapToDto)
                .toList();
    }

    @Override
    public BeneficiaryResponseDto getBeneficiariesById(Long id) {
        return BeneficiaryMapper.mapToDto(beneficiaryRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Beneficiary", "beneficiary id", id.toString())));
    }

    @Override
    public Beneficiary updateBeneficiaryStatus(Long beneficiaryId, BeneficiaryStatus beneficiaryStatus) {
        Beneficiary beneficiary=beneficiaryRepository.findById(beneficiaryId).
                orElseThrow(()->new ResourceNotFoundException("Beneficiary", "beneficiary id", beneficiaryId.toString()));

        validateStatus(beneficiary.getStatus(), beneficiaryStatus);
        beneficiary.setStatus(beneficiaryStatus);

        return beneficiaryRepository.save(beneficiary);
    }

    private void validateStatus(BeneficiaryStatus current, BeneficiaryStatus requested) {
        if (current == BeneficiaryStatus.REMOVED) {
            throw new InvalidOperationException(
                    "Removed beneficiary cannot be updated"
            );
        }


        if (requested == BeneficiaryStatus.PENDING) {
            throw new InvalidOperationException(
                    "Beneficiary cannot be changed to PENDING"
            );
        }

    }
}
