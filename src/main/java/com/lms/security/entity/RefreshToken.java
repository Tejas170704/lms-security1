package com.lms.security.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 64) private String tokenHash;
    @ManyToOne(optional = false) private User user;
    @Column(nullable = false) private Instant expiresAt;

    protected RefreshToken() {}
    public RefreshToken(String tokenHash, User user, Instant expiresAt) {
        this.tokenHash = tokenHash; this.user = user; this.expiresAt = expiresAt;
    }
    public User getUser() { return user; }
    public Instant getExpiresAt() { return expiresAt; }
}
