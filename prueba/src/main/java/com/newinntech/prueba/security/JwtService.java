package com.newinntech.prueba.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)          
                .issuedAt(now)              
                .expiration(expiry)         
                .signWith(signingKey())     
                .compact();                 
    }

    public String extractUsername(String token) {
        Claims claims = parseClaims(token);
        return claims.getSubject();
    }

    public boolean isValid(String token, String expectedUsername) {
        try {
            Claims claims = parseClaims(token);
            boolean usernameOk = expectedUsername.equals(claims.getSubject());
            boolean notExpired = claims.getExpiration().after(new Date());
            return usernameOk && notExpired;
        } catch (Exception e) {
            // Cualquier problema (firma incorrecta, token vencido...) => inválido
            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())   // verifica la firma con el secreto
                .build()
                .parseSignedClaims(token)   // parsea y valida firma + expiración
                .getPayload();
    }

}
