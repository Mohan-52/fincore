package com.fincore.accounts.controller;

import com.fincore.accounts.dto.AccountsResponseDto;
import com.fincore.accounts.dto.BalanceOperationRequest;
import com.fincore.accounts.service.IAccountsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/accounts")
@RequiredArgsConstructor
public class InternalAccountController {
    private final IAccountsService accountsService;

    @PostMapping("/{accountId}/debit")
    public ResponseEntity<Void> debit(
            @PathVariable Long accountId,
            @Valid @RequestBody BalanceOperationRequest request
    ) {

        accountsService.debit(
                accountId,
                request.amount()
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{accountId}/credit")
    public ResponseEntity<Void> credit(
            @PathVariable Long accountId,
            @Valid @RequestBody BalanceOperationRequest request
    ) {

        accountsService.credit(
                accountId,
                request.amount()
        );

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{accountId}")
   public ResponseEntity<AccountsResponseDto> getAccount(@PathVariable Long accountId){
        return ResponseEntity.ok(accountsService.getAccountById(accountId));
    }
}
