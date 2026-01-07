package com.example.online_banking_system.repository;

// 13. Talks to database for account-related queries

import com.example.online_banking_system.entity.Account;
import com.example.online_banking_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long>{

    // find account using account number
    Optional<Account> findByAccountNumber(String accountNumber);

    //  Check if user already has an account
    Optional<Account> findByUser(User user);
}
