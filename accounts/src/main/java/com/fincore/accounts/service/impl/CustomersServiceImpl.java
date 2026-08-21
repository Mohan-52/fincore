package com.fincore.accounts.service.impl;

import com.fincore.accounts.constants.CustomerStatus;
import com.fincore.accounts.dto.CustomerDto;
import com.fincore.accounts.entity.Customer;
import com.fincore.accounts.exception.CustomerAlreadyExistsException;
import com.fincore.accounts.exception.InvalidStatusTransitionException;
import com.fincore.accounts.exception.ResourceNotFoundException;
import com.fincore.accounts.mapper.CustomerMapper;
import com.fincore.accounts.repository.CustomerRepository;
import com.fincore.accounts.service.ICustomersService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer createCustomer(CustomerDto request) {
        if(customerRepository.existsByPhoneNumberOrEmail(request.phoneNumber(), request.email())){
            throw new CustomerAlreadyExistsException("Customer already exists with phone number "+request.phoneNumber()+" or email "+request.email()+" please provide valid details");
        }

        Customer customer=CustomerMapper.mapToCustomer(request, new Customer());
        return customerRepository.save(customer);
    }
    @Override
    public List<CustomerDto> getAllCustomers(){
        return customerRepository.findAll()
                .stream()
                .map(CustomerMapper::mapToDto)
                .toList();
    }

    @Override
    public CustomerDto getCustomerById(Long customerId) {
        return CustomerMapper.mapToDto(
                customerRepository.findById(customerId)
                .orElseThrow(
                        ()->new ResourceNotFoundException("Customer", "customer id",customerId.toString())
                )
        );

    }

    @Override
    public Customer updateCustomer(Long customerId,CustomerDto customerDto) {

        Customer customer=customerRepository.findById(customerId)
                .orElseThrow(()-> new ResourceNotFoundException("Customer", "customer id", customerId.toString()));

        if (customerRepository.existsByPhoneOrEmailForAnotherCustomer(
                customerDto.phoneNumber(),
                customerDto.email(),
                customerId)) {

            throw new CustomerAlreadyExistsException(
                    "Customer already exists with the given phone number or email"
            );
        }

        customer.setFirstName(customerDto.firstName());
        customer.setLastName(customerDto.lastName());
        customer.setEmail(customerDto.email());
        customer.setPhoneNumber(customerDto.phoneNumber());
        customer.setDateOfBirth(customerDto.dateOfBirth());
        customer.setPostalCode(customerDto.postalCode());
        customer.setCity(customerDto.city());
        customer.setAddress(customerDto.address());
        customer.setState(customerDto.state());

        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomerStatus(Long customerId, CustomerStatus status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer",
                                "customer id",
                                customerId.toString()
                        ));

        validateStatusTransition(customer.getStatus(), status);
        customer.setStatus(status);
        return customerRepository.save(customer);

    }

    private void validateStatusTransition(CustomerStatus current, CustomerStatus requested){
        if (current == CustomerStatus.CLOSED) {
            throw new InvalidStatusTransitionException(
                    "Closed customer cannot change status"
            );
        }

        if (current == CustomerStatus.PENDING
                && requested != CustomerStatus.ACTIVE) {
            throw new InvalidStatusTransitionException(
                    "Pending customer can only become active"
            );
        }


    }

}

