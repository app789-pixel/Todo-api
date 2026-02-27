package com.example.todo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * @author PAQUIN Pierre
 */
// Declares the PasswordEncoder bean in its own configuration class to avoid circular dependency:
// SecurityConfig -> UserService -> PasswordEncoder -> SecurityConfig (this would cause a BeanCreationException)
// Keeping it here breaks the cycle
@Configuration
public class UserConfig {

    // BCrypt is a hashing algorithm
    // Spring Security uses this bean automatically when encoding and verifying passwords.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
