package com.lms.security.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final Duration expiry;

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.access-expiry}") Duration expiry) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // rejects short secrets
        this.expiry = expiry;
    }
    public String issue(String email) { return issue(email, Instant.now()); }
    public String issue(String email, Instant issuedAt) {
        return Jwts.builder().subject(email).issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(expiry))).signWith(key).compact();
    }
    /** Throws JwtException if the signature is wrong or the token has expired. */
    public String subject(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }
    public long expiresInSeconds() { return expiry.toSeconds(); }
}
