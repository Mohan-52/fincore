package com.fincore.loans.client;

import com.fincore.loans.dto.AccountDetailsDto;
import com.fincore.loans.dto.BalanceOperationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ACCOUNTS")
public interface AccountsClient {

    @GetMapping("/api/accounts/{accountNumber}/details")
    AccountDetailsDto getAccountDetails(@PathVariable String accountNumber);

    /**
     * Credits the given amount (minor units) to an account.
     *
     * <p>Not idempotent yet: the Accounts Service accepts no transaction reference,
     * so a retry of this call credits the account a second time. See the note in
     * {@code LoanServiceImpl#disburseLoan}.
     */
    @PostMapping("/api/internal/accounts/{accountId}/credit")
    void creditAccount(@PathVariable Long accountId,
                       @RequestBody BalanceOperationRequest request);

    /**
     * Debits the given amount (minor units) from an account.
     *
     * <p>Carries the same idempotency caveat as {@link #creditAccount}: a retry
     * debits the account a second time.
     */
    @PostMapping("/api/internal/accounts/{accountId}/debit")
    void debitAccount(@PathVariable Long accountId,
                      @RequestBody BalanceOperationRequest request);
}
