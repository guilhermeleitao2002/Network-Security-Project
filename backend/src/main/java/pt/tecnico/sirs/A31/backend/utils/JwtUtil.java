package pt.tecnico.sirs.A31.backend.utils;

import io.jsonwebtoken.*;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {  
    private static final int KEY_SIZE_BYTES = 32;
    private String secretString;
    private long expirationTime = 1000 * 60 * 60; // 1 hour default
    private SecretKey secretKey;
    
    public JwtUtil() {
        // Generate a secure random key if none provided
        if (secretString == null || secretString.isEmpty()) {
            byte[] keyBytes = new byte[KEY_SIZE_BYTES];
            new SecureRandom().nextBytes(keyBytes);
            secretString = Base64.getEncoder().encodeToString(keyBytes);
        }
        secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretString));
    }

    public String generateToken(String istId) {
        if (istId == null || istId.trim().isEmpty()) {
            throw new IllegalArgumentException("istId cannot be null or empty");
        }
        
        try {
            return Jwts.builder()
                    .setSubject(istId)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(secretKey, SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            throw new JwtException("Could not generate token: " + e.getMessage());
        }
    }

    public boolean validateToken(String token, String istId) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        if (istId == null || istId.trim().isEmpty()) {
            return false;
        }
        
        try {
            String extractedIstId = extractIstId(token);
            return (istId.equals(extractedIstId) && !isTokenExpired(token));
        } catch (JwtException e) {
            return false;
        }
    }

    public String extractIstId(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }
        
        try {
            return extractClaims(token).getSubject();
        } catch (ExpiredJwtException e) {
            throw new JwtException("Token has expired");
        } catch (JwtException e) {
            throw new JwtException("Invalid token: " + e.getMessage());
        }
    }

    private boolean isTokenExpired(String token) {
        if (token == null || token.trim().isEmpty()) {
            return true;
        }
        
        try {
            return extractClaims(token).getExpiration().before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }

    private Claims extractClaims(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }
        
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw e;
        } catch (JwtException e) {
            throw new JwtException("Invalid token: " + e.getMessage());
        }
    }
}