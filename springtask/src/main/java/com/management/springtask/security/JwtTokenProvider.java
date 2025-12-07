package com.management.springtask.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JwtTokenProvider
 * 
 * This class is responsible for generating and validating JSON Web Tokens
 * (JWT).
 * It abstracts the complex logic of signing and parsing tokens.
 */
@Component
public class JwtTokenProvider {

    // Ideally, this secret should be in application.properties and loaded via
    // @Value
    // For this demo, we use a secure random key generated at runtime or a hardcoded
    // one.
    // We'll use a strong static key for consistency in this example.
    private static final String JWT_SECRET = "YourSecretKeyMustBeAtLeast32CharactersLongToWorkWithHS256";

    // Token validity in milliseconds (e.g., 24 hours)
    private static final long JWT_EXPIRATION = 86400000L;

    private final Key key;

    public JwtTokenProvider() {
        // Create a signing key from the secret
        this.key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
    }

    /**
     * Generates a JWT token for an authenticated user.
     * 
     * @param authentication The Spring Security authentication object.
     * @return A signed JWT string.
     */
    public String generateToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION);

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername()) // Use username (or email) as the subject
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256) // Sign with our secret key
                .compact();
    }

    /**
     * Extracts the username from the JWT token.
     */
    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    /**
     * Validates the JWT token.
     * Checks if it's tampered with or expired.
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken);
            return true;
        } catch (SecurityException | MalformedJwtException ex) {
            System.err.println("Invalid JWT signature");
        } catch (ExpiredJwtException ex) {
            System.err.println("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            System.err.println("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            System.err.println("JWT claims string is empty.");
        }
        return false;
    }
}
