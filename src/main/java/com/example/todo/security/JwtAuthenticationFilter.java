package com.example.todo.security;

import com.example.todo.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet filter that intercepts every incoming HTTP request exactly once (OncePerRequestFilter)
 * It extracts the JWT from the Authorization header, validate it, and populate the Spring Security
 */
@RequiredArgsConstructor
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        // Only process the header if it starts with "Bearer " (standard JWT)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Strip the "Bearer " prefix (7 characters) to get the raw JWT string
            String jwt = authHeader.substring(7);
            String username = jwtUtil.extractUsername(jwt);

            // Authenticate only if we got a valid username AND the context is not already authenticated
            // (avoids redundant DB calls if a filter earlier in the chain already set authentication)
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Load the full UserDetails (roles, password hash) from DB to enable Spring Security checks
                UserDetails userDetails = userService.loadUserByUsername(username);
                if (jwtUtil.validateToken(jwt, userDetails)) {
                    // Build an authentication token with the user's authorities; credentials are null
                    // because we've already verified the JWT — no password needed at this point
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    // Store the authentication in the SecurityContext
                    // so the rest of the request pipeline (controllers, services etc.) can access it
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        // Always continue the filter chain regardless of whether authentication succeeded
        filterChain.doFilter(request, response);
    }
}