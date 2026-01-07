package com.example.online_banking_system.service;
// 14. Contains bussiness Logic for account creation

import com.example.online_banking_system.dto.TransactionResponseDTO;
import com.example.online_banking_system.entity.Account;
import com.example.online_banking_system.entity.Transaction;
import com.example.online_banking_system.entity.User;
import com.example.online_banking_system.exception.AccountAlreadyExistsException;
import com.example.online_banking_system.exception.ResourceNotFoundException;
import com.example.online_banking_system.repository.AccountRepository;
import com.example.online_banking_system.repository.TransactionRepository;
import com.example.online_banking_system.repository.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository, TransactionRepository transactionRepository){
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // create new bank account for logged-in user
    public Account createAccount(String userEmail){

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  Check if account already exists
        accountRepository.findByUser(user).ifPresent(account -> {
            throw new AccountAlreadyExistsException("User already has an account");
        });

        //The backend auto-generates a unique account number using UUID to avoid duplication and ensure consistency. Clients cannot control it.
        String accountNumber = UUID.randomUUID().toString();   //System generates the account number

        BigDecimal initialBalance = BigDecimal.ZERO;

        Account account = new Account(
                accountNumber,
                initialBalance,
                user
        );

        return accountRepository.save(account);
    }

    // Test 404 by Forcing Exception in Service
    public Account getAccountById(Long id, String userEmail) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // 🔐 OWNERSHIP CHECK
        if (!account.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You are not allowed to access this account");
        }

        return account;
    }


    // 18.1 deposit amount
    @Transactional
    public void deposit(Long accountId, BigDecimal amount, String userEmail){
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        //  OWNERSHIP CHECK (MOST IMPORTANT LINE)
        if (!account.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You are not allowed to access this account");
        }

        BigDecimal newBalance =account.getBalance().add(amount);

        account.setBalance(newBalance);

        Transaction tx = new Transaction();

        tx.setAccount(account);
        tx.setType("DEPOSIT");
        tx.setAmount(amount);
        tx.setBalanceAfter(newBalance);
        tx.setTimestamp(LocalDateTime.now());

        transactionRepository.save(tx);
        accountRepository.save(account);
    }


    // 18.2 withdraw amount
    @Transactional
    public void withdraw(Long accountId, BigDecimal amount, String userEmail){
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // OWNERSHIP CHECK (MOST IMPORTANT LINE)
        if (!account.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You are not allowed to access this account");
        }

        if(account.getBalance().compareTo(amount) < 0){
            throw new IllegalStateException("Insufficient balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);

        account.setBalance(newBalance);

        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setType("WITHDRAW");
        tx.setAmount(amount);
        tx.setBalanceAfter(newBalance);
        tx.setTimestamp(LocalDateTime.now());

        transactionRepository.save(tx);
        accountRepository.save(account);
    }

    // 18.4
    // Only logged-in user’s data
    // No account ID exposed
    // Sorted + paginated
    // 19.1
    public Page<TransactionResponseDTO> getMyTransactions(String userEmail, int page, int size){

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = accountRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        Page<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByTimestampDesc(
                        account.getId(),
                        PageRequest.of(page, size)
                );

        return transactions.map(tx ->
                new TransactionResponseDTO(
                        tx.getId(),
                        tx.getType(),
                        tx.getAmount(),
                        tx.getBalanceAfter(),
                        tx.getTimestamp()
                ));
    }
}
