package com.todoapp.userservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Service for token generation and validation
 * Using reactive patterns - token operations run on boundedElastic scheduler
 */
@Service
@Slf4j
public class JwtService {
    
    private final SecretKey secretKey;
    private final long expirationMillis;
    
    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") long expirationMillis) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }
    
    public Mono<String> generateToken(String userId, String email, String role) {
        return Mono.fromCallable(() -> {
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);
            claims.put("email", email);
            claims.put("role", role);
            
            Instant now = Instant.now();
            Instant expiration = now.plus(expirationMillis, ChronoUnit.MILLIS);
            
            return Jwts.builder()
                .claims(claims)
                .subject(userId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
        }).subscribeOn(Schedulers.boundedElastic())
          .doOnSuccess(token -> log.debug("Generated JWT token for user: {}", userId));
    }
    
    public Mono<Claims> validateAndExtractClaims(String token) {
        return Mono.fromCallable(() -> 
            Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
        ).subscribeOn(Schedulers.boundedElastic())
          .doOnError(ex -> log.error("Failed to validate token", ex));
    }
    
    public Mono<String> extractUserId(String token) {
        return validateAndExtractClaims(token)
            .map(Claims::getSubject);
    }
    
    public long getExpirationMillis() {
        return expirationMillis;
    }
}
