package com.fincore.accounts.controller;

import com.fincore.accounts.dto.*;
import com.fincore.accounts.entity.Accounts;
import com.fincore.accounts.entity.Customer;
import com.fincore.accounts.service.ICustomersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "REST API for Customers in Fincore",
        description = "REST APIs in Fincore to FETCH customer details"
)
@RestController
@RequestMapping(path="/api/customers", produces = {MediaType.APPLICATION_JSON_VALUE})
@RequiredArgsConstructor
public class CustomerController {
    private static final Logger logger= LoggerFactory.getLogger(CustomerController.class);
    private final ICustomersService iCustomersService;

    @PostMapping
    public ResponseDto createCustomer(@Valid @RequestBody CustomerDto request){
         Customer savedCustomer= iCustomersService.createCustomer(request);
         return new ResponseDto(HttpStatus.CREATED.getReasonPhrase(),"Customer Successfully created with id "+savedCustomer.getId());
    }

    @GetMapping("/{customerId}")
    public CustomerDto getCustomerById(@PathVariable Long customerId){
        return iCustomersService.getCustomerById(customerId);
    }

    @GetMapping
    public List<CustomerDto> getAllCustomer(){
        return iCustomersService.getAllCustomers();
    }

    @PutMapping("/{customerId}")
    public ResponseDto updateCustomer(@PathVariable Long customerId,@RequestBody CustomerDto request){
        iCustomersService.updateCustomer(customerId, request);
        return new ResponseDto(HttpStatus.OK.getReasonPhrase(),"Customer Successfully updated");
    }

    @PatchMapping("/{customerId}/status")
    public ResponseDto updateCustomerStatus(@PathVariable Long customerId, @RequestBody CustomerStatusDto statusDto){
        iCustomersService.updateCustomerStatus(customerId, statusDto.status());
        return new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Status successfully updated");
    }

    @GetMapping("/{customerId}/accounts")
    public List<AccountsResponseDto> getCustomersAccounts(@PathVariable Long customerId){
        return iCustomersService.getCustomerAccounts(customerId);
    }



}
