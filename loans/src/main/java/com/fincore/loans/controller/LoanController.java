package com.fincore.loans.controller;

import com.fincore.loans.dto.LoanDisbursementResponseDto;
import com.fincore.loans.dto.LoanInstallmentResponseDto;
import com.fincore.loans.dto.LoanRepaymentRequestDto;
import com.fincore.loans.dto.LoanRepaymentResponseDto;
import com.fincore.loans.dto.LoanResponseDto;
import com.fincore.loans.dto.LoanSummaryResponseDto;
import com.fincore.loans.service.ILoanQueryService;
import com.fincore.loans.service.ILoanRepaymentService;
import com.fincore.loans.service.ILoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(
        path = "/api/loans",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class LoanController {

    private final ILoanService loanService;
    private final ILoanRepaymentService loanRepaymentService;
    private final ILoanQueryService loanQueryService;

    @PutMapping("/{loanNumber}/disburse")
    public ResponseEntity<LoanDisbursementResponseDto> disburseLoan(
            @PathVariable String loanNumber) {

        return ResponseEntity.ok(loanService.disburseLoan(loanNumber));
    }

    @PostMapping("/{loanNumber}/repayments")
    public ResponseEntity<LoanRepaymentResponseDto> repayLoan(
            @PathVariable String loanNumber,
            @Valid @RequestBody LoanRepaymentRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanRepaymentService.repay(loanNumber, request));
    }

    @GetMapping("/{loanNumber}")
    public ResponseEntity<LoanResponseDto> getLoan(@PathVariable String loanNumber) {
        return ResponseEntity.ok(loanQueryService.getLoan(loanNumber));
    }

    @GetMapping
    public ResponseEntity<List<LoanResponseDto>> getLoansByAccount(
            @RequestParam String accountNumber) {

        return ResponseEntity.ok(
                loanQueryService.getLoansByAccountNumber(accountNumber)
        );
    }

    @GetMapping("/{loanNumber}/summary")
    public ResponseEntity<LoanSummaryResponseDto> getLoanSummary(
            @PathVariable String loanNumber) {

        return ResponseEntity.ok(loanQueryService.getLoanSummary(loanNumber));
    }

    @GetMapping("/{loanNumber}/installments")
    public ResponseEntity<Page<LoanInstallmentResponseDto>> getLoanInstallments(
            @PathVariable String loanNumber,
            @PageableDefault(size = 20, sort = "installmentNumber", direction = Sort.Direction.ASC)
            Pageable pageable) {

        return ResponseEntity.ok(
                loanQueryService.getInstallments(loanNumber, pageable)
        );
    }
}
