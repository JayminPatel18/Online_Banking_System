package com.example.online_banking_system.controller;
// 4. Controller handles HTTP requests and delegates logic to service layer.
//      Entry point for client requests
//      Exposes REST APIs
//      Calls service layer
import com.example.online_banking_system.entity.User;
import com.example.online_banking_system.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import  org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController //  Marks this class as a REST API controller. Returns JSON, not HTML
@RequestMapping("/api/users")  // Base URL for all user APIs  -> "POST /api/users/register"
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/register") // Handles user registration request
    public ResponseEntity<User> registerUser(@RequestBody User user){    // Proper HTTP status handling
        User savedUser = userService.registerUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    // ✅ ADMIN ONLY
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ ADMIN ONLY
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }
}



// Test api -> "POST http://localhost:8080/api/users/register"

//      Postman / Frontend
//              ↓
//      UserController  (API Layer)
//              ↓
//      UserService     (Business Logic)
//              ↓
//      UserRepository  (DB Access)
//              ↓
//      PostgreSQL      (Database)