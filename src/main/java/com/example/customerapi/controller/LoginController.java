//package com.example.customerapi.controller;
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.web.bind.annotation.*;
// 
//import com.example.customerapi.model.LoginRequest;
//import com.example.customerapi.model.User;
//import com.example.customerapi.repository.UserRepository;

// 
//@RestController
//@RequestMapping("/api/auth") // Prefix all API routes
//public class LoginController {
// 
//    @Autowired
//    private UserRepository userRepo;
// 
//    @Autowired
//    private BCryptPasswordEncoder passwordEncoder;
// 
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
//        User user = userRepo.findByUsername(loginRequest.getUsername());
// 
//        if (user != null && passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
//            return ResponseEntity.ok(Map.of("role", user.getRole()));
//        } else {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
//        }
//    }
// 
//    @PostMapping("/register")
//    public ResponseEntity<?> register(@RequestBody User user) {
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        userRepo.save(user);
//        return ResponseEntity.ok("User registered successfully");
//    }
//}

package com.example.customerapi.controller;

import com.example.customerapi.dto.LoginRequest;
import com.example.customerapi.model.User;
import com.example.customerapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";  // maps to login.html
    }

    @PostMapping("/login")
    public String processLogin(@ModelAttribute("loginRequest") LoginRequest loginRequest, Model model) {
        User user = userRepo.findByUsername(loginRequest.getUsername());

        if (user == null) {
            model.addAttribute("error", "Invalid username");
            return "login";
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            model.addAttribute("error", "Invalid password");
            return "login";
        }

        if (!user.getRole().equalsIgnoreCase(loginRequest.getRole())) {
            model.addAttribute("error", "Role mismatch");
            return "login";
        }

        // Redirect based on role
        if (user.getRole().equalsIgnoreCase("admin")) {
            return "redirect:/admin/dashboard";
        } else if (user.getRole().equalsIgnoreCase("advisor")) {
            return "redirect:/advisor/dashboard";
        } else {
            model.addAttribute("error", "Unknown role");
            return "login";
        }
    }
}



