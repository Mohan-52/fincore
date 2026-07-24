package com.fincore.accounts.service.impl;

import com.fincore.accounts.dto.AccountsDto;
import com.fincore.accounts.dto.CardsDto;
import com.fincore.accounts.dto.CustomerDetailsDto;
import com.fincore.accounts.dto.LoansDto;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Customer;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.AccountsMapper;
import com.fincore.accounts.mapper.CustomerMapper;
import com.fincore.accounts.repository.AccountsRepository;
import com.fincore.accounts.repository.CustomerRepository;
import com.fincore.accounts.service.ICustomersService;
import com.fincore.accounts.service.client.CardsFeignClient;
import com.fincore.accounts.service.client.LoansFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private final AccountsRepository accountsRepository;
    private final CustomerRepository customerRepository;
    private final CardsFeignClient cardsFeignClient;
    private final LoansFeignClient loansFeignClient;

    @Override
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId) {
        Customer customer=customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));
        Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString())
        );

        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));

        ResponseEntity<LoansDto> loansDtoResponseEntity = loansFeignClient.fetchLoanDetails(correlationId, mobileNumber);
        if(loansDtoResponseEntity!=null){
            customerDetailsDto.setLoansDto(loansDtoResponseEntity.getBody());
        }


        ResponseEntity<CardsDto> cardsDtoResponseEntity = cardsFeignClient.fetchCardDetails(correlationId, mobileNumber);
        if (cardsDtoResponseEntity!=null){
            customerDetailsDto.setCardsDto(cardsDtoResponseEntity.getBody());
        }

        return customerDetailsDto;
    }
}
