package com.lms.security.service;

import com.lms.security.dto.Dtos.UserView;
import com.lms.security.entity.*;
import com.lms.security.exception.ApiException;
import com.lms.security.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final RefreshTokenRepository tokens;
    public UserService(UserRepository users, RefreshTokenRepository tokens) { this.users = users; this.tokens = tokens; }

    public List<UserView> all() { return users.findAll().stream().map(UserView::of).toList(); }

    public UserView me(String email) {
        return users.findByEmail(email).map(UserView::of).orElseThrow(UserService::notFound);
    }
    public UserView changeRole(Long id, Role role, String actor) {
        User u = other(id, actor);
        u.setRole(role);
        return UserView.of(u);
    }
    /** Enabling also clears a lock. Disabling revokes all refresh tokens. */
    public UserView changeStatus(Long id, boolean enabled, String actor) {
        User u = other(id, actor);
        u.setEnabled(enabled);
        if (enabled) u.unlock(); else tokens.deleteByUser(u);
        return UserView.of(u);
    }
    private User other(Long id, String actor) {
        User u = users.findById(id).orElseThrow(UserService::notFound);
        if (u.getEmail().equals(actor))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admins cannot change their own role or status");
        return u;
    }
    private static ApiException notFound() { return new ApiException(HttpStatus.NOT_FOUND, "User not found"); }
}
