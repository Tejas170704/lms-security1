package com.lms.security.service;

import com.lms.security.dto.Dtos.*;
import com.lms.security.entity.*;
import com.lms.security.exception.ApiException;
import com.lms.security.repository.*;
import com.lms.security.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final RefreshTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final Duration refreshExpiry, lockDuration;
    private final int maxAttempts;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository users, RefreshTokenRepository tokens, PasswordEncoder encoder, JwtService jwt,
            @Value("${app.jwt.refresh-expiry}") Duration refreshExpiry,
            @Value("${app.lock.duration}") Duration lockDuration,
            @Value("${app.lock.max-attempts}") int maxAttempts) {
        this.users = users; this.tokens = tokens; this.encoder = encoder; this.jwt = jwt;
        this.refreshExpiry = refreshExpiry; this.lockDuration = lockDuration; this.maxAttempts = maxAttempts;
    }

    @Transactional
    public UserView register(Register r) {
        String email = normalise(r.email());
        if (users.findByEmail(email).isPresent())
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        return UserView.of(users.save(new User(r.name().trim(), email, encoder.encode(r.password()), Role.STUDENT)));
    }

    // noRollbackFor: the failed-attempt counter must be saved even though we throw
    @Transactional(noRollbackFor = ApiException.class)
    public Tokens login(Login r) {
        User u = users.findForLogin(normalise(r.email())).orElseThrow(AuthService::badCredentials);
        if (u.isLocked()) throw new ApiException(HttpStatus.LOCKED, "Account is locked. Try again later");
        if (u.getLockedUntil() != null) u.unlock(); // lock period is over
        if (!encoder.matches(r.password(), u.getPasswordHash())) {
            u.recordFailure(maxAttempts, lockDuration);
            throw badCredentials();
        }
        if (!u.isEnabled()) throw new ApiException(HttpStatus.FORBIDDEN, "Account is disabled");
        u.unlock();
        return newTokens(u);
    }

    /** Rotates the refresh token: each one works only once. */
    @Transactional(noRollbackFor = ApiException.class)
    public Tokens refresh(String raw) {
        RefreshToken t = tokens.findByTokenHash(hash(raw)).orElseThrow(AuthService::badToken);
        tokens.delete(t);
        if (t.getExpiresAt().isBefore(Instant.now()) || !t.getUser().isEnabled()) throw badToken();
        return newTokens(t.getUser());
    }

    @Transactional
    public void logout(String raw) { tokens.findByTokenHash(hash(raw)).ifPresent(tokens::delete); }

    private Tokens newTokens(User u) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new RefreshToken(hash(raw), u, Instant.now().plus(refreshExpiry)));
        return new Tokens(jwt.issue(u.getEmail()), raw, "Bearer", jwt.expiresInSeconds());
    }
    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private static String normalise(String email) { return email.trim().toLowerCase(Locale.ROOT); }
    private static ApiException badCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
    private static ApiException badToken() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
    }
}
