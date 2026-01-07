package com.example.online_banking_system.security;

// 7. JWT is a signed token that carries user identity and expires automatically — no server session needed.

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
//    Secret key used to SIGN the JWT
    private final String SECRET_KEY = "this-is-a-very-secure-jwt-secret-key-256bit";
    // Convert string to secure SecretKey
    private final SecretKey secretKey =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
//    Token validity time   -> 1000ms = 1 second, 60 seconds = 1 minutes, 60 minutes = 1 hour
    private final long EXPIRATION_TIME = 1000 * 60 * 60;

    private Key getSignKey(){
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

//    this method creates a NEW JWT token for a logged-in user
    public String generateToken(String email, String role){
        return Jwts.builder()
                .setSubject((email))
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract all claims (This fixes your error)
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

//    Extract user's email from JWT token
//    To know "Which user is making this request?"

    public String extractEmail(String token){
        return getClaims(token).getSubject();
    }

    public String extractRole(String token){
        return extractAllClaims(token).get("role", String.class);
    }

//    Check whether token is VALID or NOT
//    Protect APIs from unauthorized access
    public boolean validateToken(String token){
        try{
            // if token parsing fails -> exception thrown
            getClaims(token);
            return true;
        } catch (Exception e){
            // token is invalid / expired / tampered
            return false;
        }
    }
//    Decode the JWT token and extract payload (claims)
//    Used internally only by JwtUtil
    private Claims getClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}
