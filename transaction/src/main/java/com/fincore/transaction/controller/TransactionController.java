package com.fincore.transaction.controller;

import com.fincore.transaction.dto.*;
import com.fincore.transaction.service.ITransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        path = "/api/transactions",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class TransactionController {

    private final ITransactionService transactionService;

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponseDto> transfer(
            @Valid @RequestBody TransferRequestDto request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        TransferResponseDto transaction =
                transactionService.initiateTransfer(
                        request,
                        idempotencyKey
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transaction);
    }

    @PostMapping("/deposits")
    public ResponseEntity<DepositResponseDto> deposit(
            @Valid @RequestBody DepositRequestDto request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        DepositResponseDto transaction =
                transactionService.deposit(request, idempotencyKey);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transaction);
    }

    @PostMapping("/withdrawals")
    public ResponseEntity<WithdrawalResponseDto> withdraw(
            @Valid @RequestBody WithdrawalRequestDto request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        WithdrawalResponseDto transaction =
                transactionService.withdraw(request, idempotencyKey);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transaction);
    }

    @GetMapping("/{transactionReference}")
    public ResponseEntity<TransactionDto> getTransaction(
            @PathVariable String transactionReference
    ) {

        return ResponseEntity.ok(
                transactionService.getTransaction(
                        transactionReference
                )
        );
    }

    @GetMapping
    public ResponseEntity<Page<TransactionDto>> getTransactionHistory(
            @RequestParam String accountNumber,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                transactionService.getTransactionHistory(
                        accountNumber,
                        pageable
                )
        );
    }
}
