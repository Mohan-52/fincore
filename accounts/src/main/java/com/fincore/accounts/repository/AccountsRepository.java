package com.fincore.accounts.repository;

import com.fincore.accounts.constants.AccountType;
import com.fincore.accounts.entity.Accounts;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;
import java.util.Optional;

public interface AccountsRepository extends JpaRepository<Accounts, Long> {
    boolean existsByCustomerIdAndAccountType(Long customerId, AccountType type);
    Optional<Accounts> findByAccountNumber(String accountNumber);
    List<Accounts> findByCustomerId(Long customerId);
//    Optional<Accounts> findById(Long id);
}
