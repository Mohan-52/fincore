package com.fincore.loans.controller;

import com.fincore.loans.LoansApplication;
import com.fincore.loans.dto.LoanApplicationRequestDto;
import com.fincore.loans.dto.LoanApplicationResponseDto;
import com.fincore.loans.service.ILoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans/applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final ILoanApplicationService loanApplicationService;

    @PostMapping
    public ResponseEntity<LoanApplicationResponseDto> applyForLoan(@RequestBody @Valid LoanApplicationRequestDto request){
        return ResponseEntity.status(HttpStatus.CREATED).body(loanApplicationService.applyForLoan(request));
    }

    @GetMapping("/{applicationNum}")
    public ResponseEntity<LoanApplicationResponseDto> getLoanDetailsByAccNum(@PathVariable String applicationNum){
        return ResponseEntity.ok(loanApplicationService.getLoanApplicationByAppNum(applicationNum));
    }

    @GetMapping("/customer/{id}")
    public ResponseEntity<List<LoanApplicationResponseDto>> getCustomerLoanApplications(@PathVariable Long id){
        return ResponseEntity.ok(loanApplicationService.getCustomersLoansApplications(id));

    }
}
