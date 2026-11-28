package com.example.customerapi.controller;

import com.example.customerapi.model.User;
import com.example.customerapi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) String error,
                                @RequestParam(required = false) String roleMismatch,
                                @RequestParam(required = false) String unknownRole,
                                Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password.");
        } else if (roleMismatch != null) {
            model.addAttribute("error", "Role mismatch: that account is not registered with the role you chose.");
        } else if (unknownRole != null) {
            model.addAttribute("error", "This account has no valid role.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Authentication authentication,
                               Model model, RedirectAttributes redirectAttributes) {
        boolean byAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        String error = userService.register(user, byAdmin);
        if (error != null) {
            user.setPassword(null);
            model.addAttribute("error", error);
            return "register";
        }
        redirectAttributes.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login";
    }
}
