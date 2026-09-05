package com.fincore.accounts.mapper;

import com.fincore.accounts.constants.CustomerStatus;
import com.fincore.accounts.dto.CustomerDto;
import com.fincore.accounts.entity.Customer;

public class CustomerMapper {
    public static Customer mapToCustomer(CustomerDto customerDto, Customer customer) {
       customer.setFirstName(customerDto.firstName());
       customer.setLastName(customerDto.lastName());
       customer.setEmail(customerDto.email());
       customer.setPhoneNumber(customerDto.phoneNumber());
       customer.setDateOfBirth(customerDto.dateOfBirth());
       customer.setPostalCode(customerDto.postalCode());
       customer.setCity(customerDto.city());
       customer.setAddress(customerDto.address());
       customer.setState(customerDto.state());
       customer.setStatus(CustomerStatus.ACTIVE);

       return customer;
    }

    public static CustomerDto mapToDto(Customer customer){
       return new CustomerDto(
               customer.getId(),
               customer.getFirstName(),
               customer.getLastName(),
               customer.getEmail(),
               customer.getPhoneNumber(),
               customer.getDateOfBirth(),
               customer.getPostalCode(),
               customer.getCity(),
               customer.getAddress(),
               customer.getState(),
               customer.getStatus()
       );
    }
}
