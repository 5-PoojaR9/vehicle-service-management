package com.example.customerapi.service;

import com.example.customerapi.model.User;
import com.example.customerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Checks and saves a new user. Returns an error message, or null when the user was saved.
     *
     * @param createdByAdmin true when a logged-in admin is creating the account
     */
    public String register(User user, boolean createdByAdmin) {
        String username = user.getUsername() == null ? "" : user.getUsername().trim();
        String role = user.getRole() == null ? "" : user.getRole().trim().toUpperCase();

        if (username.length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            return "Password must be at least 6 characters.";
        }
        if (!role.equals("ADMIN") && !role.equals("ADVISOR")) {
            return "Please choose a role: Admin or Service Advisor.";
        }
        if (userRepo.findByUsername(username) != null) {
            return "That username is already taken.";
        }
        // Only the very first admin can sign themselves up. After that, only an admin can create admins.
        if (role.equals("ADMIN") && !createdByAdmin && userRepo.existsByRoleIgnoreCase("ADMIN")) {
            return "An admin already exists. Ask an admin to create admin accounts.";
        }

        user.setId(0);
        user.setUsername(username);
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepo.save(user);
        return null;
    }
}
