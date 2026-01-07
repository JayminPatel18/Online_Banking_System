package com.example.online_banking_system.repository;

//2. UserRepository is used to talk to the database
//It allows your Spring Boot application to:
//        Save users
//        Fetch users
//        Check if a user already exists
//        Avoid writing SQL manually
//“UserRepositor+++
// y acts as the data access layer. It abstracts database operations using Spring Data JPA so we can perform CRUD operations without writing SQL, following clean architecture principles.”
import com.example.online_banking_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
