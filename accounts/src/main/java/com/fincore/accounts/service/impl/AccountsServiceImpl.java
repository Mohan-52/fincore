package com.fincore.accounts.service.impl;


import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.constants.CustomerStatus;
import com.fincore.accounts.dto.AccountDetailsDto;
import com.fincore.accounts.dto.AccountsResponseDto;
import com.fincore.accounts.dto.CreateAccountRequestDto;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Customer;
import com.fincore.accounts.exception.InvalidStatusTransitionException;
import com.fincore.accounts.exception.ResourceAlreadyExistsException;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.AccountsMapper;
import com.fincore.accounts.mapper.CustomerMapper;
import com.fincore.accounts.repository.AccountsRepository;
import com.fincore.accounts.repository.CustomerRepository;
import com.fincore.accounts.service.IAccountsService;
import com.fincore.accounts.service.ITransactionLimitService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AccountsServiceImpl implements IAccountsService {

    private static final Logger log= LoggerFactory.getLogger(AccountsServiceImpl.class);
    private final AccountsRepository accountsRepository;
    private final CustomerRepository customerRepository;
    private final ITransactionLimitService transactionLimitService;

    @Transactional
    @Override
    public Accounts createAccount(CreateAccountRequestDto request) {

        if(!customerRepository.existsByIdAndStatus(request.customerId(), CustomerStatus.ACTIVE)){
            throw new ResourceNotFoundException("Customer", "customer id", request.customerId().toString());
        }

        if(accountsRepository.existsByCustomerIdAndAccountType(request.customerId(), request.accountType())){
            throw new ResourceAlreadyExistsException("You already have "+request.accountType()+" account");
        }


        Accounts account=AccountsMapper.mapToAccounts(request, new Accounts());
        account= accountsRepository.save(account);
        account.setAccountNumber(generateAccountNumber(account.getId()));

        Accounts savedAccounts= accountsRepository.save(account);
        transactionLimitService.createDefaultLimits(savedAccounts);

        return savedAccounts;
    }

    @Override
    public AccountsResponseDto getAccountByAccNum(String accountNumber) {
        return AccountsMapper.mapTODto(accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Account", "account number", accountNumber)));
    }

    @Override
    public Accounts updateAccountStatus(String accountNumber, AccountStatus status) {
        Accounts accounts=accountsRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()->new ResourceNotFoundException("Account", "account number", accountNumber));

        validateAccountStatus(accounts.getStatus(), status);
        accounts.setStatus(status);
        return accountsRepository.save(accounts);

    }

    @Override
    public AccountDetailsDto getAccountDetails(String accountNumber) {

        Accounts account = accountsRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account",
                                "account number",
                                accountNumber
                        ));

        Customer customer = customerRepository
                .findById(account.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer",
                                "customer id",
                                account.getCustomerId().toString()
                        ));

        return new AccountDetailsDto(AccountsMapper.mapTODto(account), CustomerMapper.mapToDto(customer));
    }

    @Override
    public AccountsResponseDto getAccountById(Long id) {
        Accounts accounts= accountsRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Account", "account id", id.toString()));
        return AccountsMapper.mapTODto(accounts);
    }

    public void validateAccountStatus(AccountStatus current, AccountStatus requested){
        if(current==AccountStatus.CLOSED){
            throw new InvalidStatusTransitionException("Closed Account can't change status");
        }

        if((current == AccountStatus.PENDING && requested!=AccountStatus.ACTIVE)){
            throw new InvalidStatusTransitionException(
                    "Pending Account can only become active"
            );
        }
    }

    private String generateAccountNumber(Long accountId){
        return String.format(
                "FIN%02d%04d",
                LocalDate.now().getYear()%100,
                accountId
        );
    }

    @Override
    @Transactional
    public void debit(Long accountId, Long amount) {

        Accounts account = accountsRepository.findById(accountId)
                .orElseThrow(() ->
                       new ResourceNotFoundException("Account", "account id", accountId.toString()));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        if (account.getCurrentBalance() < amount) {
            throw new IllegalStateException(
                    "Insufficient available balance"
            );
        }

        account.setCurrentBalance(
                account.getCurrentBalance() - amount
        );

        accountsRepository.save(account);
    }

    @Override
    @Transactional
    public void credit(Long accountId, Long amount) {

        Accounts account = accountsRepository.findById(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account", "account id", accountId.toString()));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }

        account.setCurrentBalance(
                account.getCurrentBalance() + amount
        );

        accountsRepository.save(account);
    }
}
