package com.example.online_banking_system.controller;

import com.example.online_banking_system.dto.TransactionResponseDTO;
import com.example.online_banking_system.entity.Account;
import com.example.online_banking_system.entity.Transaction;
import com.example.online_banking_system.service.AccountService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private  AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    @GetMapping("/test")
    public String accountTest() {
        return "ACCOUNT access successful";
    }

    // Create bank account for logged-in user
    @PostMapping("/create")
    public Account createAccount(@Parameter(hidden = true)Authentication authentication){

        String email = authentication.getName();

        return accountService.createAccount(email);
    }

    // create api deposit amount
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{id}/deposit")
    public ResponseEntity<String> deposit(
            @PathVariable Long id,
            @RequestParam BigDecimal amount,
            Authentication authentication){

        String email = authentication.getName();
        accountService.deposit(id, amount, email);
        return ResponseEntity.ok("Deposit Successful");
    }

    // create api withdraw
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<String> withdraw(
            @PathVariable Long id,
            @RequestParam BigDecimal amount,
            Authentication authentication ){

        String email = authentication.getName();
        accountService.withdraw(id, amount, email);
        return ResponseEntity.ok("Withdraw Successful");
    }

    // Get api request to fetch transaction
    // This endpoint is protected by JWT (as per your SecurityConfig).
    @GetMapping("/transactions")
    public Page<TransactionResponseDTO> getMyTransactions(
            @Parameter(hidden = true) Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size ){

        String email = authentication.getName();
        return accountService.getMyTransactions(email, page, size);
    }

    // account not found
    // ✅ USER + ADMIN
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public Account getAccount(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        return accountService.getAccountById(id, email);
    }

}
