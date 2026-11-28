package com.example.customerapi.repository;

import com.example.customerapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);

    boolean existsByRoleIgnoreCase(String role);
}
