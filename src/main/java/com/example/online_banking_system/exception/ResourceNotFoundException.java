package com.example.online_banking_system.exception;

// 19 Exception Handling
//In a real banking application, errors must be:
//
//  Clear to the client (API user)
//  Safe (no stack traces exposed)
//  Consistent (same response format)
//  Instead of ugly server errors ❌, we return clean JSON responses ✅.


public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message){
        super(message);
    }
}
