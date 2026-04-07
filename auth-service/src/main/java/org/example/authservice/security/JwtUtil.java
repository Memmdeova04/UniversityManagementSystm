package org.example.authservice.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.example.authservice.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // ==================== ACCESS TOKEN ====================
    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("username", user.getUsername());
        claims.put("userId", user.getId());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ==================== REFRESH TOKEN ====================
    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ==================== REFRESH TOKEN-DƏN ACCESS TOKEN YENİLƏ ====================
    public String refreshAccessToken(String refreshToken) {
        if (!validateToken(refreshToken)) {
            throw new JwtException("Refresh token yanlış və ya vaxtı keçib.");
        }

        Claims claims = parseToken(refreshToken);
        String userId = claims.getSubject();

        // Yeni access token yaradılır (yalnız userId ilə, role yoxdur - sadə refresh)
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ==================== TOKEN PARSE ====================
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ==================== TOKEN VALIDATE ====================
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token vaxtı keçib: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("Token dəstəklənmir: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Token yanlış formatdadır: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("Token boşdur: {}", e.getMessage());
        }
        return false;
    }

    // ==================== TOKEN-DƏN USER ID AL ====================
    public Long getUserIdFromToken(String token) {
        return Long.valueOf(parseToken(token).getSubject());
    }

    // ==================== TOKEN-DƏN ROLE AL ====================
    public String getRoleFromToken(String token) {
        return parseToken(token).get("role", String.class);
    }

    // ==================== TOKEN VAXTINI YOXLA ====================
    public boolean isTokenExpired(String token) {
        try {
            Date expDate = parseToken(token).getExpiration();
            return expDate.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
    public String generateTempToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("username", user.getUsername());
        claims.put("userId", user.getId());
        claims.put("temp", true);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 300000)) // 5 dəqiqə
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
}