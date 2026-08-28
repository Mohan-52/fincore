package com.fincore.accounts.controller;

import com.fincore.accounts.dto.BeneficiaryResponseDto;
import com.fincore.accounts.dto.BeneficiaryStatusDto;
import com.fincore.accounts.dto.CreateBeneficiaryDto;
import com.fincore.accounts.dto.ResponseDto;
import com.fincore.accounts.entity.Beneficiary;
import com.fincore.accounts.service.IBeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final IBeneficiaryService iBeneficiaryService;


    @PostMapping("/accounts/{accountNumber}/beneficiaries")
    public ResponseEntity<ResponseDto> addBeneficiary(@PathVariable String accountNumber, @RequestBody CreateBeneficiaryDto request){
        Beneficiary beneficiary= iBeneficiaryService.addBeneficiary(accountNumber, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ResponseDto(HttpStatus.CREATED.getReasonPhrase(), "Beneficiary successfully added"));

    }

    @GetMapping("/accounts/{accountNumber}/beneficiaries")
    public ResponseEntity<List<BeneficiaryResponseDto>> getBeneficiaries(@PathVariable String accountNumber){
        return ResponseEntity.ok(iBeneficiaryService.getBeneficiaries(accountNumber));
    }

    @GetMapping("/beneficiaries/{beneficiaryId}")
    public ResponseEntity<BeneficiaryResponseDto> getBeneficiary(@PathVariable Long beneficiaryId){
        return ResponseEntity.ok(iBeneficiaryService.getBeneficiariesById(beneficiaryId));
    }

    @PatchMapping("/beneficiaries/{beneficiaryId}/status")
    public ResponseEntity<ResponseDto> updateBeneficiary(@PathVariable Long beneficiaryId, @RequestBody BeneficiaryStatusDto request){
        Beneficiary beneficiary=iBeneficiaryService.updateBeneficiaryStatus(beneficiaryId, request.beneficiaryStatus());
        return ResponseEntity.ok(new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Beneficiary successfully updated with "+beneficiary.getStatus()));
    }

}
