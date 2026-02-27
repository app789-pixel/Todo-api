package com.example.todo.security;

import com.example.todo.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Main Spring Security configuration: defines which routes are public, enables JWT, and disables sessions
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;        // custom filter that validates the Bearer token
    private final UserService userService;
    private static final String DEFAULT_PATTERN = "/**";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf().disable()                           // Disable CSRF: not needed for stateless REST APIs (tokens already protect against this)
                .authorizeRequests()
                .antMatchers("/auth/**").permitAll()        // Public endpoints: anyone can register or log in without a token
                .antMatchers("/h2-console/**").permitAll()     // allow H2 console
                .anyRequest().authenticated()                   // All other endpoints require a valid JWT
                .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)     // Stateless: Spring Security will never create or use an HTTP session
                .and()                                          // Every request must carry its own JWT
                .headers()
                .frameOptions().sameOrigin()
                .and()
                .userDetailsService(userService)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)     // Insert our JWT filter BEFORE Spring's default username/password filter, so that token-based auth is attempted first on every request
                .build();
    }

    // Expose the AuthenticationManager as a bean so AuthController can inject and use it directly
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}