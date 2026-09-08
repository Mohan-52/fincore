package com.fincore.loans.client;

import com.fincore.loans.dto.AccountDetailsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ACCOUNTS")
public interface AccountsClient {
    @GetMapping("/api/accounts/{accountNumber}/details")
    AccountDetailsDto getAccountDetails(@PathVariable String accountNumber);
}