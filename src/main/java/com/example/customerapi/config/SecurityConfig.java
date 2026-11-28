package com.example.customerapi.config;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
 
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
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/users/create").permitAll()
                .requestMatchers("/api/records/**").hasAnyRole("ADMIN", "ADVISOR")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults())
        	.logout(logout -> logout
            .logoutSuccessUrl("/index")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .permitAll());
        return http.build();
    }
 
 
}