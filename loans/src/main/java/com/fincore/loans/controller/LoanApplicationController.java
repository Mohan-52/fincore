package com.fincore.loans.controller;

import com.fincore.loans.dto.LoanApplicationRequestDto;
import com.fincore.loans.dto.LoanApplicationResponseDto;
import com.fincore.loans.dto.LoanRejectionRequestDto;
import com.fincore.loans.service.ILoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(
        path = "/api/loans/applications",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class LoanApplicationController {

    private final ILoanApplicationService loanApplicationService;

    @PostMapping
    public ResponseEntity<LoanApplicationResponseDto> applyForLoan(@RequestBody @Valid LoanApplicationRequestDto request){
        return ResponseEntity.status(HttpStatus.CREATED).body(loanApplicationService.applyForLoan(request));
    }

    @GetMapping("/{applicationNumber}")
    public ResponseEntity<LoanApplicationResponseDto> getLoanApplication(
            @PathVariable String applicationNumber){
        return ResponseEntity.ok(
                loanApplicationService.getLoanApplicationByAppNum(applicationNumber)
        );
    }

    @GetMapping
    public ResponseEntity<List<LoanApplicationResponseDto>> getApplicationsByAccount(
            @RequestParam String accountNumber){
        return ResponseEntity.ok(
                loanApplicationService.getApplicationsByAccountNumber(accountNumber)
        );
    }

    @GetMapping("/customer/{id}")
    public ResponseEntity<List<LoanApplicationResponseDto>> getCustomerLoanApplications(@PathVariable Long id){
        return ResponseEntity.ok(loanApplicationService.getCustomersLoansApplications(id));
    }

    @PutMapping("/{applicationNumber}/approve")
    public ResponseEntity<LoanApplicationResponseDto> approveLoan(@PathVariable String applicationNumber){
        return ResponseEntity.ok(loanApplicationService.approveLoan(applicationNumber));
    }

    @PutMapping("/{applicationNumber}/reject")
    public ResponseEntity<LoanApplicationResponseDto> rejectLoan(
            @PathVariable String applicationNumber,
            @Valid @RequestBody(required = false) LoanRejectionRequestDto request){

        return ResponseEntity.ok(
                loanApplicationService.rejectLoan(
                        applicationNumber,
                        request == null ? null : request.reason()
                )
        );
    }
}
