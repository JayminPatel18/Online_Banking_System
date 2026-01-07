package com.example.online_banking_system.service;
// 3. UserService contains the business logic of your application
// Email must be unique
// Password must be encrypted

// UserService handles business logic such as validation and password encryption. It acts as an intermediary between controller and repository to ensure clean separation of concerns
import com.example.online_banking_system.entity.User;
import com.example.online_banking_system.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service    // marks this as business logic layer
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user){

        // Check if email already exists
        if(userRepository.findByEmail(user.getEmail()).isPresent()){
            throw new RuntimeException("Email already registered");
        }

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save user
        return userRepository.save(user);
    }

    // ✅ NEW: GET ALL USERS (ADMIN)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ NEW: DELETE USER (ADMIN)
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
