package com.example.workspace_service.config;

import com.example.workspace_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // 1. Read the Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extract the JWT token
        String token = authHeader.substring(7); // Remove "Bearer " prefix

        try {
            System.out.println("Request path: " + request.getRequestURI());
            System.out.println("Authorization header exists: " + (authHeader != null));

            boolean valid = jwtService.isTokenValid(token);

            System.out.println("Is JWT valid: " + valid);

            if (valid) {
                UUID userId = jwtService.extractUserId(token);

                System.out.println("Extracted user ID: " + userId);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                Collections.emptyList()
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);

                System.out.println("Authentication set successfully");
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            e.printStackTrace();
        }

        // 8. Continue to the next filter
        filterChain.doFilter(request, response);
    }


}
