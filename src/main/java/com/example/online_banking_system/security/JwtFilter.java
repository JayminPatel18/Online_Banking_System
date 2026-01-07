package com.example.online_banking_system.security;
// 10. JwtFilter checks every request, verifies the JWT token, and allows or blocks access.
// All security-related components are grouped under the security package.
// Ensures JWT is checked once per HTTP request.

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter{

    // Used to validate and extract data from JWT
    private final JwtUtil jwtUtil;

    // Constructor Injection
    public JwtFilter(JwtUtil jwtUtil){
        this.jwtUtil = jwtUtil;
    }

    // This method runs for EVERY incoming HTTP request
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException{

        // Read Authorization header from request
        String authHeader = request.getHeader("Authorization");

        String token = null;
        String email = null;

        // Check if header exist and start with "Bearer"
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            // Extract token by removing "Bearer "
            token = authHeader.substring(7);

            // Extract email from token
            email = jwtUtil.extractEmail(token);
        }

        if(email != null &&
            SecurityContextHolder.getContext().getAuthentication() == null){

            // Validate token
            if(jwtUtil.validateToken(token)){

                // create authentication object
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, null, null);

                // Attach request detail
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);

    }

}
