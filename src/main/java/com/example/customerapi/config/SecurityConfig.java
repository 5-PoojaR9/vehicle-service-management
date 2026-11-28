package com.example.customerapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Pages anyone can open without logging in
                .requestMatchers("/", "/index", "/login", "/register", "/error",
                        "/css/**", "/assest/**", "/site.webmanifest").permitAll()
                .requestMatchers("/admin/**", "/customer/**", "/view_details", "/api/**").hasRole("ADMIN")
                .requestMatchers("/advisor/**").hasRole("ADVISOR")
                .anyRequest().authenticated()
            )
            // Real login handled by Spring Security, using our own login page
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(roleBasedSuccessHandler())
                .failureUrl("/login?error")
                .permitAll()
            )
            // Lets tools like Postman call the /api endpoints with a username and password
            .httpBasic(Customizer.withDefaults())
            // The JSON API is used by tools, not browser forms, so it doesn't need CSRF tokens
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/index")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll());
        return http.build();
    }

    /**
     * After a successful login, check the role picked on the login page matches the
     * user's real role, then send them to the right dashboard.
     */
    private AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            String actualRole = roleOf(authentication);
            String chosenRole = request.getParameter("role");

            if (chosenRole != null && !chosenRole.isBlank() && !chosenRole.equalsIgnoreCase(actualRole)) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                response.sendRedirect(request.getContextPath() + "/login?roleMismatch");
                return;
            }

            if ("ADMIN".equals(actualRole)) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            } else if ("ADVISOR".equals(actualRole)) {
                response.sendRedirect(request.getContextPath() + "/advisor/dashboard");
            } else {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                response.sendRedirect(request.getContextPath() + "/login?unknownRole");
            }
        };
    }

    private static String roleOf(Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name.startsWith("ROLE_")) {
                return name.substring("ROLE_".length());
            }
        }
        return "";
    }
}
