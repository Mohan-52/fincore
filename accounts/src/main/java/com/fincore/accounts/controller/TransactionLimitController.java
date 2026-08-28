package com.fincore.accounts.controller;

import com.fincore.accounts.dto.AccountLimit;
import com.fincore.accounts.dto.ResponseDto;
import com.fincore.accounts.service.ITransactionLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionLimitController {

    private final ITransactionLimitService iTransactionLimitService;

    @GetMapping("/accounts/{accountNumber}/limits")
    public ResponseEntity<AccountLimit> getTransactionLimit(@PathVariable String accountNumber){
        return ResponseEntity.ok(iTransactionLimitService.getLimits(accountNumber));
    }

    @PutMapping("/accounts/{accountNumber}/limits")
    public ResponseEntity<AccountLimit> updateTransactionLimit(@PathVariable String accountNumber, @RequestBody AccountLimit request){
        return ResponseEntity.ok(iTransactionLimitService.updateLimits(accountNumber, request));
    }
}
