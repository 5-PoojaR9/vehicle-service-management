package com.example.customerapi.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.customerapi.model.LoginRequest;
import com.example.customerapi.model.User;
import com.example.customerapi.repository.UserRepository;

@Controller
public class ViewController {
	 @Autowired
	    private UserRepository userRepo;

//	    @Autowired
//	    private PasswordEncoder passwordEncoder;
	    @Autowired
	    private BCryptPasswordEncoder passwordEncoder;

//    @GetMapping("/login")
//    public String loginPage() {
//        return "login"; // loads login.html
//    }
//    
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
//        User user = userRepo.findByUsername(loginRequest.getUsername());
//        
//        if (user != null && passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
// {
//            return ResponseEntity.ok(Map.of("role", user.getRole()));
//        } else {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
//        }
//    }
//    @GetMapping("/index")
//    public String indexPage() {
//        return "index"; // loads login.html
//    }
//    @GetMapping("/register")
//    public String showRegisterPage() {
//        return "register"; // loads register.html
//    }
//    @PostMapping("/register")
//    public String registerUser(@ModelAttribute User user) {
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        userRepo.save(user);
//        return "login"; // after registration, go to login
//    }
//    @GetMapping("/admin/dashboard")
//    public String adminDasboard() {
//        return "admin_dashboard"; 
//    }
//    @GetMapping("/advisor/dashboard")
//    public String advisorDasboard() {
//        return "advisor_dashboard"; 
//    }
    
   
    

//    @GetMapping("/dashboard")
//    public String DashboardPage() {
//        return "dashboard"; // loads login.html
//    }
//	    @GetMapping("/login")
//	    public String loginPage() {
//	        return "login"; // renders login.html
//	    }
	 
//	    @GetMapping("/register")
//	    public String showRegisterPage() {
//	        return "register"; // renders register.html
//	    }
	 
	    @GetMapping("/index")
	    public String indexPage() {
	        return "index"; // renders index.html
	    }
	 
	    @GetMapping("/admin/dashboard")
	    public String adminDasboard() {
	        return "admin_dashboard";
	    }
	 
	    @GetMapping("/advisor/home")
	    public String advisorHomePage() {
	        return "advisor_dashboard";
	    }
	    
	    @GetMapping("/view_details")
	    public String viewDetailsPage() {
	        return "view_details"; // renders view_details.html
	    }

}

