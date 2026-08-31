package com.fincore.transaction.client;

import com.fincore.transaction.dto.AccountLimit;
import com.fincore.transaction.dto.AccountsResponseDto;
import com.fincore.transaction.dto.BalanceOperationRequest;
import com.fincore.transaction.dto.BeneficiaryResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ACCOUNTS")
public interface AccountsClient {

    @GetMapping("/api/accounts/{accountNumber}")
    AccountsResponseDto getAccount(
            @PathVariable("accountNumber") String accountNumber
    );

    @GetMapping("/api/beneficiaries/{beneficiaryId}")
    BeneficiaryResponseDto getBeneficiary(
            @PathVariable("beneficiaryId") Long beneficiaryId
    );



    @GetMapping("/api/accounts/{accountNumber}/limits")
    AccountLimit getTransactionLimit(
            @PathVariable("accountNumber") String accountNumber
    );

    @PostMapping("/api/internal/accounts/{accountId}/debit")
    void debit(
            @PathVariable("accountId") Long accountId,
            @RequestBody BalanceOperationRequest request
    );

    @PostMapping("/api/internal/accounts/{accountId}/credit")
    void credit(
            @PathVariable("accountId") Long accountId,
            @RequestBody BalanceOperationRequest request
    );
}
