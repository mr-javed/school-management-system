package com.school.backend.features.auth.security;

import com.school.backend.features.auth.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

    private final SecretKey signingKey;
    private final String issuer;
    private final long expirationMs;

    public record IssuedToken(String token, long expiresInMs) {}

    public record TokenClaims(String subjectEmail, String role, Long userId) {}

    public JwtProvider(
            @Value("${app.jwt.secret:change-this-to-a-strong-256-bit-secret-key-for-voithox-school-2026}")
                    String secret,
            @Value("${app.jwt.issuer:https://voithox.com}") String issuer,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.issuer = issuer;
        this.expirationMs = expirationMs;
    }

    public IssuedToken generateToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMs);

        String token = Jwts.builder()
                .subject(user.getEmail())
                .issuer(issuer)
                .claim("uid", user.getId())
                .claim("role", user.getRole().name())
                .claim("name", user.getFullName())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();

        return new IssuedToken(token, expirationMs);
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public TokenClaims extractClaims(String token) {
        Claims claims = parseClaims(token);
        Object uidObj = claims.get("uid");
        Long uid = uidObj instanceof Number n ? n.longValue() : null;
        return new TokenClaims(claims.getSubject(), claims.get("role", String.class), uid);
    }

    public boolean isValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }
}