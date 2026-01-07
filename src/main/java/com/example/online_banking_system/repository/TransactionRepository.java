package com.example.online_banking_system.repository;

// 18. create transaction repository  -> Spring can talk to the database.
// Repository abstracts database operations.

import com.example.online_banking_system.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // 18.3 Latest first
    // Supports pagination + sorting
    Page<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId, Pageable pageable);
}
