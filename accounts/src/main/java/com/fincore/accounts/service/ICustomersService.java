package com.fincore.accounts.service;


import com.fincore.accounts.constants.CustomerStatus;
import com.fincore.accounts.dto.AccountsResponseDto;
import com.fincore.accounts.dto.CustomerDto;
import com.fincore.accounts.entity.Customer;

import java.util.List;

public interface ICustomersService {
    Customer createCustomer(CustomerDto request);
    List<CustomerDto> getAllCustomers();
    CustomerDto getCustomerById(Long customerId);
    Customer updateCustomer(Long customerId,CustomerDto request);
    Customer updateCustomerStatus(Long customerId, CustomerStatus status);
    List<AccountsResponseDto> getCustomerAccounts(Long customerId);
}
