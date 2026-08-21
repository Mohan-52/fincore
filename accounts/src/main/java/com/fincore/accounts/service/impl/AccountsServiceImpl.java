package com.fincore.accounts.service.impl;


import com.fincore.accounts.dto.CustomerDto;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Customer;
import com.fincore.accounts.exception.CustomerAlreadyExistsException;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.AccountsMapper;
import com.fincore.accounts.mapper.CustomerMapper;
import com.fincore.accounts.repository.AccountsRepository;
import com.fincore.accounts.repository.CustomerRepository;
import com.fincore.accounts.service.IAccountsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountsServiceImpl implements IAccountsService {

    private static final Logger log= LoggerFactory.getLogger(AccountsServiceImpl.class);
    private final AccountsRepository accountsRepository;
    private final CustomerRepository customerRepository;


}
