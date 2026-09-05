package com.fincore.cards.client;

import com.fincore.cards.dto.AccountDetailsDto;
import com.fincore.cards.dto.AccountsResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ACCOUNTS")
public interface AccountsClient {
    @GetMapping("/api/accounts/{accountNumber}/details")
    AccountDetailsDto getAccountDetails(@PathVariable String accountNumber);

    @GetMapping("/api/internal/accounts/{accountId}")
    AccountsResponseDto getAccount(@PathVariable Long accountId);
}