package com.example.online_banking_system.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // Simple admin-only test API
    @GetMapping("/test")
    public String adminTest() {
        return "ADMIN access successful";
    }
}