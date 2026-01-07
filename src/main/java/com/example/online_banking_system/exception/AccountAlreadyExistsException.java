package com.example.online_banking_system.exception;
// 15. Represents a business rule violation, not a system crash.
public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException(String message) {
        super(message);
    }
}