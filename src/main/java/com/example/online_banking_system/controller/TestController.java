package com.example.online_banking_system.controller;

// 11. test api

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    // This API is PROTECTED by JWT
    @GetMapping("/hello")
    public String hello() {
        return "JWT Filter is working!";
    }
}