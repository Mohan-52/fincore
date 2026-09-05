package com.fincore.transaction.service.impl;


import com.fincore.transaction.client.AccountsClient;
import com.fincore.transaction.constants.AccountStatus;
import com.fincore.transaction.constants.BeneficiaryStatus;
import com.fincore.transaction.constants.TransactionStatus;
import com.fincore.transaction.constants.TransactionType;
import com.fincore.transaction.dto.*;
import com.fincore.transaction.entity.Transaction;
import com.fincore.transaction.exception.InsufficientBalanceException;
import com.fincore.transaction.exception.ResourceNotFoundException;
import com.fincore.transaction.exception.TransactionLimitExceededException;
import com.fincore.transaction.exception.TransactionProcessingException;
import com.fincore.transaction.mapper.TransactionMapper;
import com.fincore.transaction.repository.TransactionRepository;
import com.fincore.transaction.service.ITransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements ITransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountsClient accountsClient;

    private Optional<Transaction> findExistingTransaction(
            String idempotencyKey) {

        return transactionRepository
                .findByIdempotencyKey(idempotencyKey);
    }

    private void markAsProcessing(Transaction transaction) {

        transaction.setStatus(TransactionStatus.PROCESSING);

        transactionRepository.save(transaction);
    }

    private void markAsCompleted(Transaction transaction) {

        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    private void markAsFailed(
            Transaction transaction,
            String failureReason) {

        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setFailureReason(failureReason);

        transactionRepository.save(transaction);
    }

    private void validateIdempotencyKey(String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key is required"
            );
        }
    }

    private Transaction createTransaction(
            String idempotencyKey,
            Long sourceAccountId,
            Long destinationAccountId,
            Long beneficiaryId,
            TransactionType transactionType,
            Long amount,
            String currency,
            String description) {

        return Transaction.builder()
                .transactionReference(generateTransactionReference())
                .sourceAccountId(sourceAccountId)
                .destinationAccountId(destinationAccountId)
                .beneficiaryId(beneficiaryId)
                .transactionType(transactionType)
                .amount(amount)
                .currency(currency)
                .status(TransactionStatus.INITIATED)
                .description(description)
                .idempotencyKey(idempotencyKey)
                .build();
    }


    @Override
    @Transactional
    public TransferResponseDto initiateTransfer(
            TransferRequestDto request,
            String idempotencyKey
    ) {

        // 1. Validate Idempotency-Key
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key is required"
            );
        }

        // 2. Check for duplicate request
        Optional<Transaction> existingTransaction =
                transactionRepository.findByIdempotencyKey(idempotencyKey);

        if (existingTransaction.isPresent()) {
            return TransactionMapper.mapToTransferResponseDto(existingTransaction.get(), "FIN2600"+existingTransaction.get().getSourceAccountId().toString(), "FIN2600"+existingTransaction.get().getDestinationAccountId().toString());
        }

        // 3. Get source account
        AccountsResponseDto sourceAccount =
                accountsClient.getAccount(
                        request.sourceAccountNumber()
                );

        // 4. Validate source account
        if (sourceAccount.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Source account is not active"
            );
        }

        // 5. Check sufficient balance
        if (sourceAccount.balance() < request.amount()) {
            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        // 6. Get beneficiary
        BeneficiaryResponseDto beneficiary =
                accountsClient.getBeneficiary(
                        request.beneficiaryId()
                );

        // 7. Validate beneficiary
        if (beneficiary.status() != BeneficiaryStatus.VERIFIED) {
            throw new IllegalStateException(
                    "Beneficiary is not verified"
            );
        }

        // 8. Prevent transfer to the same account
        if (sourceAccount.accountNumber()
                .equals(beneficiary.accountNumber())) {

            throw new IllegalStateException(
                    "Source and destination accounts cannot be the same"
            );
        }

        // 9. Check whether beneficiary belongs to FinCore
        boolean internalAccount =
                beneficiary.accountNumber() != null
                        && beneficiary.accountNumber().startsWith("FIN");

        /*
         * Currently we only support internal FinCore transfers.
         * External bank transfer integration can be added later.
         */
        if (!internalAccount) {
            throw new UnsupportedOperationException(
                    "External bank transfers are not supported yet"
            );
        }

        // 10. Get destination account
        AccountsResponseDto destinationAccount =
                accountsClient.getAccount(
                        beneficiary.accountNumber()
                );

        // 11. Validate destination account
        if (destinationAccount.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Destination account is not active"
            );
        }

        // 12. Validate currency
        if (!sourceAccount.currency()
                .equals(destinationAccount.currency())) {

            throw new IllegalStateException(
                    "Source and destination currencies must match"
            );
        }

        // 13. Get transaction limits
        AccountLimit limits =
                accountsClient.getTransactionLimit(
                        sourceAccount.accountNumber()
                );

        // 14. Check per-transaction limit
        if (request.amount() > limits.perTransaction()) {
            throw new TransactionLimitExceededException(
                    "Amount exceeds per transaction limit"
            );
        }

        // 15. Calculate today's transfer usage
        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.plusDays(1).atStartOfDay();

        Long usedToday =
                transactionRepository.getTransactionAmountForPeriod(
                        sourceAccount.accountId(),
                        TransactionType.TRANSFER,
                        TransactionStatus.COMPLETED,
                        startOfDay,
                        endOfDay
                );

        // 16. Check daily transfer limit
        if (usedToday + request.amount()
                > limits.dailyTransfer()) {

            throw new TransactionLimitExceededException(
                    "Daily transfer limit exceeded"
            );
        }

        // 17. Create transaction
        Transaction transaction = Transaction.builder()
                .transactionReference(
                        generateTransactionReference()
                )
                .sourceAccountId(
                        sourceAccount.accountId()
                )
                .destinationAccountId(
                        destinationAccount.accountId()
                )
                .beneficiaryId(
                        beneficiary.beneficiaryId()
                )
                .transactionType(
                        TransactionType.TRANSFER
                )
                .amount(
                        request.amount()
                )
                .currency(
                        sourceAccount.currency()
                )
                .status(
                        TransactionStatus.INITIATED
                )
                .description(
                        request.description()
                )
                .idempotencyKey(
                        idempotencyKey
                )
                .build();

        transaction =
                transactionRepository.save(transaction);

        try {

            // 18. Move transaction to PROCESSING
            transaction.setStatus(
                    TransactionStatus.PROCESSING
            );

            transactionRepository.save(transaction);

            // 19. Debit source account
            accountsClient.debit(
                    sourceAccount.accountId(),
                    new BalanceOperationRequest(
                            request.amount()
                    )
            );

            // 20. Credit destination account
            accountsClient.credit(
                    destinationAccount.accountId(),
                    new BalanceOperationRequest(
                            request.amount()
                    )
            );

            // 21. Mark transaction as COMPLETED
            transaction.setStatus(
                    TransactionStatus.COMPLETED
            );

            transaction.setCompletedAt(
                    LocalDateTime.now()
            );

            transactionRepository.save(transaction);

        } catch (Exception ex) {

            // 22. Mark transaction as FAILED
            transaction.setStatus(
                    TransactionStatus.FAILED
            );

            transactionRepository.save(transaction);

            throw new TransactionProcessingException(
                    "Transaction processing failed"
            );
        }

        // 23. Return transaction response
        return TransactionMapper.mapToTransferResponseDto(transaction, sourceAccount.accountNumber(), destinationAccount.accountNumber());
    }

    private String generateTransactionReference() {
        return "TXN-" +
                LocalDate.now().format(
                        DateTimeFormatter.BASIC_ISO_DATE
                ) +
                "-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }

    @Override
    @Transactional
    public DepositResponseDto deposit(DepositRequestDto request, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key is required"
            );
        }

        Optional<Transaction> existingTransaction =
                transactionRepository.findByIdempotencyKey(
                        idempotencyKey
                );

        if (existingTransaction.isPresent()) {
            return TransactionMapper.mapTODepositResponseDto(existingTransaction.get(), request.accountNumber());
        }

        // 1. Get account
        AccountsResponseDto account =
                accountsClient.getAccount(
                        request.accountNumber()
                );

        // 2. Validate account status
        if (account.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        // 3. Get transaction limits
        AccountLimit limits =
                accountsClient.getTransactionLimit(
                        request.accountNumber()
                );

        // 4. Check daily deposit usage
        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.plusDays(1).atStartOfDay();

        Long depositedToday =
                transactionRepository.getTransactionAmountForPeriod(
                        account.accountId(),
                        TransactionType.DEPOSIT,
                        TransactionStatus.COMPLETED,
                        startOfDay,
                        endOfDay
                );

        // 5. Check daily deposit limit
        if (depositedToday + request.amount()
                > limits.dailyDeposit()) {

            throw new IllegalStateException(
                    "Daily deposit limit exceeded"
            );
        }

        // 6. Create transaction
        Transaction transaction = Transaction.builder()
                .transactionReference(
                        generateTransactionReference()
                )
                .sourceAccountId(null)
                .destinationAccountId(
                        account.accountId()
                )
                .beneficiaryId(null)
                .transactionType(
                        TransactionType.DEPOSIT
                )
                .amount(
                        request.amount()
                )
                .currency(
                        account.currency()
                )
                .status(
                        TransactionStatus.INITIATED
                )
                .description(
                        request.description()
                ).idempotencyKey(idempotencyKey)
                .build();

        transaction =
                transactionRepository.save(transaction);

        try {

            // 7. Mark as processing
            transaction.setStatus(
                    TransactionStatus.PROCESSING
            );

            transactionRepository.save(transaction);

            // 8. Credit account
            accountsClient.credit(
                    account.accountId(),
                    new BalanceOperationRequest(
                            request.amount()
                    )
            );

            // 9. Mark transaction completed
            transaction.setStatus(
                    TransactionStatus.COMPLETED
            );

            transaction.setCompletedAt(
                    LocalDateTime.now()
            );

            transactionRepository.save(transaction);

        } catch (Exception ex) {

            // 10. Mark transaction failed
            transaction.setStatus(
                    TransactionStatus.FAILED
            );

            transactionRepository.save(transaction);

            throw new TransactionProcessingException(
                    "Deposit processing failed"
            );
        }

        // 11. Return response
        return TransactionMapper.mapTODepositResponseDto(transaction, account.accountNumber());
    }

    @Override
    @Transactional
    public WithdrawalResponseDto withdraw(
            WithdrawalRequestDto request,
            String idempotencyKey
    ) {

        // 1. Validate Idempotency-Key
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key is required"
            );
        }

        // 2. Check duplicate request
        Optional<Transaction> existingTransaction =
                transactionRepository.findByIdempotencyKey(
                        idempotencyKey
                );

        if (existingTransaction.isPresent()) {
            return TransactionMapper.mapTOWithDrawResponseDto(existingTransaction.get(), request.accountNumber());
        }

        // 3. Get account
        AccountsResponseDto account =
                accountsClient.getAccount(
                        request.accountNumber()
                );

        // 4. Validate account status
        if (account.status() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        // 5. Check sufficient balance
        if (account.balance() < request.amount()) {
            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        // 6. Get transaction limits
        AccountLimit limits =
                accountsClient.getTransactionLimit(
                        request.accountNumber()
                );

        // 7. Check per-transaction withdrawal limit
        if (request.amount() > limits.perTransaction()) {
            throw new TransactionLimitExceededException(
                    "Amount exceeds per transaction limit"
            );
        }

        // 8. Calculate today's withdrawal usage
        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.plusDays(1).atStartOfDay();

        Long withdrawnToday =
                transactionRepository.getTransactionAmountForPeriod(
                        account.accountId(),
                        TransactionType.WITHDRAWAL,
                        TransactionStatus.COMPLETED,
                        startOfDay,
                        endOfDay
                );

        // 9. Check daily withdrawal limit
        if (withdrawnToday + request.amount()
                > limits.dailyWithdrawal()) {

            throw new TransactionLimitExceededException(
                    "Daily withdrawal limit exceeded"
            );
        }

        // 10. Create transaction
        Transaction transaction = Transaction.builder()
                .transactionReference(
                        generateTransactionReference()
                )
                .sourceAccountId(
                        account.accountId()
                )
                .destinationAccountId(null)
                .beneficiaryId(null)
                .transactionType(
                        TransactionType.WITHDRAWAL
                )
                .amount(
                        request.amount()
                )
                .currency(
                        account.currency()
                )
                .status(
                        TransactionStatus.INITIATED
                )
                .description(
                        request.description()
                )
                .idempotencyKey(
                        idempotencyKey
                )
                .build();

        transaction =
                transactionRepository.save(transaction);

        try {

            // 11. Mark transaction as processing
            transaction.setStatus(
                    TransactionStatus.PROCESSING
            );

            transactionRepository.save(transaction);

            // 12. Debit account
            accountsClient.debit(
                    account.accountId(),
                    new BalanceOperationRequest(
                            request.amount()
                    )
            );

            // 13. Mark transaction completed
            transaction.setStatus(
                    TransactionStatus.COMPLETED
            );

            transaction.setCompletedAt(
                    LocalDateTime.now()
            );

            transactionRepository.save(transaction);

        } catch (Exception ex) {

            // 14. Mark transaction failed
            transaction.setStatus(
                    TransactionStatus.FAILED
            );

            transactionRepository.save(transaction);

            throw new TransactionProcessingException(
                    "Withdrawal processing failed"
            );
        }

        // 15. Return response
        return TransactionMapper.mapTOWithDrawResponseDto(transaction, account.accountNumber());
    }

    @Override
    public TransactionDto getTransaction(String transactionReference) {
        Transaction transaction =
                transactionRepository.findByTransactionReference(
                                transactionReference
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Transaction", "transaction reference", transactionReference)
                        );


        return TransactionMapper.mapToTransactionDto(transaction);

    }

    @Override
    @Transactional
    public Page<TransactionDto> getTransactionHistory(
            String accountNumber,
            Pageable pageable) {

        AccountsResponseDto account =
                accountsClient.getAccount(accountNumber);

        Page<Transaction> transactions =
                transactionRepository
                        .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
                                account.accountId(),
                                account.accountId(),
                                pageable
                        );

        return transactions.map(TransactionMapper::mapToTransactionDto);
    }
}
