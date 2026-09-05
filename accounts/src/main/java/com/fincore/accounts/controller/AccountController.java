package com.fincore.accounts.controller;


import com.fincore.accounts.dto.*;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Beneficiary;
import com.fincore.accounts.service.IAccountsService;
import com.fincore.accounts.service.IBeneficiaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping(path = "/api/accounts", produces = {MediaType.APPLICATION_JSON_VALUE})
@RequiredArgsConstructor
public class AccountController {

    private static final Logger logger= LoggerFactory.getLogger(AccountController.class);
    private final IAccountsService iAccountsService;


    @PostMapping
    public ResponseEntity<ResponseDto> createAccount(@RequestBody CreateAccountRequestDto requestDto){
        Accounts account=iAccountsService.createAccount(requestDto);
        return new ResponseEntity<>(new ResponseDto(HttpStatus.CREATED.getReasonPhrase(), "Account successfully created with account number "+account.getAccountNumber()), HttpStatus.CREATED);
    }

    @GetMapping("/{accountNumber}")
    public AccountsResponseDto getAccount(@PathVariable String accountNumber){
        return iAccountsService.getAccountByAccNum(accountNumber);
    }

    @PatchMapping("/{accountNumber}/status")
    public ResponseEntity<ResponseDto> updateAccountStatus(@PathVariable String accountNumber, @RequestBody AccountStatusDto request){
        Accounts savedAccount= iAccountsService.updateAccountStatus(accountNumber, request.accountStatus());
        return new ResponseEntity<>(new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Account successfully updated with status "+savedAccount.getStatus().toString()), HttpStatus.OK);
    }

    @GetMapping("/{accountNumber}/details")
    public ResponseEntity<AccountDetailsDto> getAccountDetails(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(iAccountsService.getAccountDetails(accountNumber));
    }

}
