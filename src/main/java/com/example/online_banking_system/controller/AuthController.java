package com.example.online_banking_system.controller;

// 9. Handles authentication logic only

import com.example.online_banking_system.dto.LoginRequest;
import com.example.online_banking_system.entity.User;
import com.example.online_banking_system.exception.InvalidCredentialsException;
import com.example.online_banking_system.repository.UserRepository;
import com.example.online_banking_system.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    // Repository used to fetch user from database;
    private final UserRepository userRepository;
    // Used to verify encrypted password
    private final BCryptPasswordEncoder passwordEncoder;
    // used to generate JWT token
    private final JwtUtil jwtUtil;

    // Constructor injection(recommend in spring boot)
    public AuthController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Login URl
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request){
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(
                request.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // generate JWT token after successfull login
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "email", user.getEmail(),
                "role", user.getRole()
        ));
    }


}

//  Client → email/password
//  Server → validate
//  Server → JWT
//  Client → stores token


//  Request (email + password)
//            ↓
//  Fetch user from DB
//            ↓
//  Match encrypted password
//            ↓
//  Generate JWT token
//            ↓
//  Return token to client