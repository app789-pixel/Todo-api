package com.example.todo.service;

import com.example.todo.dto.RegisterRequest;
import com.example.todo.entity.Role;
import com.example.todo.exception.UserAlreadyExistsException;
import com.example.todo.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// Implements UserDetailsService so Spring Security can call loadUserByUsername() during the login flow and JWT validation.
@RequiredArgsConstructor
@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;      // BCryptPasswordEncoder injected from UserConfig


    // Registers a new user account
    // Throws UserAlreadyExistsException if the username is already taken.
    public void register(RegisterRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException("User already exists: " + req.getUsername());
        }
        com.example.todo.entity.User user = new com.example.todo.entity.User();
        user.setUsername(req.getUsername());
        // Hash the plain text password before storing it, never save raw passwords
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        // New users always get ROLE_USER, ROLE_ADMIN must be assigned manually
        user.setRoles(Set.of(Role.ROLE_USER));
        userRepository.save(user);
    }

    // Utility method to look up the full User entity by username
    public Optional<com.example.todo.entity.User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }


    // Called by Spring Security during login (via AuthenticationManager) and by JwtAuthenticationFilter
    // Converts the User entity into a Spring Security UserDetails object that holds the credentials and authorities.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.example.todo.entity.User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())   // the BCrypt hash; Spring Security will verify it
                .authorities(user.getRoles().stream()   // Convert Role enum values to Spring Security GrantedAuthority objects
                        .map(r -> new SimpleGrantedAuthority(r.name()))
                        .collect(Collectors.toList()))
                .build();
    }
}