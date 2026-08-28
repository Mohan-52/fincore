package com.fincore.accounts.repository;

import com.fincore.accounts.constants.CustomerStatus;
import com.fincore.accounts.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhoneNumberOrEmail(String mobileNumber, String email);

    @Query(""" 
             SELECT COUNT(c) > 0 
             FROM Customer c WHERE c.id <> :customerId
             AND (c.phoneNumber = :phoneNumber OR c.email = :email)
             """)

    boolean existsByPhoneOrEmailForAnotherCustomer(@Param("phoneNumber") String phoneNumber,
                                                   @Param("email") String email,
                                                   @Param("customerId") Long customerId
    );

    boolean existsByIdAndStatus(Long customerId, CustomerStatus status);
}
