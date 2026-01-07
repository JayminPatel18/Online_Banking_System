package com.example.online_banking_system.security;
//6. Spring Security blocks all endpoints by default.
//ecause:
//        You added Spring Security dependency
//        But you did NOT configure security rules yet
// So Spring Security says:
//        “You are not authenticated → I will block the request.”
//
//   That’s why even /api/users/register is blocked.

//Spring Security:
//        Protects ALL APIs
//        Requires authentication
//        Returns 401 Unauthorized

//create a SecurityConfig class and tell Spring:
//      “Allow /api/users/register without authentication.”

import jakarta.servlet.Filter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity   // ✅ REQUIRED for @PreAuthorize
public class SecurityConfig {

    private final JwtUtil jwtUtil;

    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    // Inject JwtAuthFilter directly
    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter(jwtUtil);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        http
                // Disable CSRF (REST API)
                .csrf(csrf -> csrf.disable())
                // Stateless Session (JWT)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        // swagger / open API
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        // Auth APIs
                        .requestMatchers("/auth/**", "/api/users/register").permitAll()
                        // Admin only
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // User + Admin
                        .requestMatchers("/api/accounts/**").hasAnyRole("USER", "ADMIN")
                        // Everything else
                        .anyRequest().authenticated()

                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("""
                                        {
                                            "status": 401,
                                            "error" : "Unauthorized",
                                            "message": "JWT is missing or invalid"
                                        }                                    
                                    """);
                        })
                        .accessDeniedHandler(((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json");
                            response.getWriter().write("""
                                        {
                                            "status" : 403,
                                            "error" : "Forbidden",
                                            "message" : "You do not have permission to access this resource"
                                        }
                                    """);
                        }))
                )
                // Jwt Filter
                .addFilterBefore((Filter) jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
