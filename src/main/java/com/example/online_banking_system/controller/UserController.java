package com.example.online_banking_system.controller;
// 4. Controller handles HTTP requests and delegates logic to service layer.
//      Entry point for client requests
//      Exposes REST APIs
//      Calls service layer
import com.example.online_banking_system.entity.User;
import com.example.online_banking_system.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import  org.springframework.web.bind.annotation.*;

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