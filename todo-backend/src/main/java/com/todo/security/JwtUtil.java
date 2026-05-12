package com.todo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-token-expire-ms}")
    private long accessTokenExpireMs;

    @Value("${app.jwt.refresh-token-expire-ms}")
    private long refreshTokenExpireMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // HS256 至少需要 256 位 key
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 256 bits (32 bytes).");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(Long userId, String username, String role) {
        return generate(userId, username, role, "access", accessTokenExpireMs);
    }

    public String generateRefreshToken(Long userId, String username) {
        return generate(userId, username, null, "refresh", refreshTokenExpireMs);
    }

    private String generate(Long userId, String username, String role, String type, long expireMs) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", userId);
        claims.put("type", type);
        if (role != null) claims.put("role", role);
        Date now = new Date();
        Date exp = new Date(now.getTime() + expireMs);
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserId(String token) {
        Object uid = parse(token).get("uid");
        return Long.valueOf(uid.toString());
    }

    public String getUsername(String token) {
        return parse(token).getSubject();
    }

    public String getType(String token) {
        return parse(token).get("type", String.class);
    }

    public String getRole(String token) {
        return parse(token).get("role", String.class);
    }

    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            log.debug("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    public long getAccessTokenExpireSeconds() {
        return accessTokenExpireMs / 1000;
    }
}
