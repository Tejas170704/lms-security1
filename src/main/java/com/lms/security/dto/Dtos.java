package com.lms.security.dto;

import com.lms.security.entity.*;
import jakarta.validation.constraints.*;

public final class Dtos {
    private Dtos() {}
    public static final String STRONG = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[!-~]{8,64}$";

    public record Register(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotNull @Pattern(regexp = STRONG, message = "needs 8-64 characters with upper, lower, digit and symbol, no spaces")
            String password) {}
    public record Login(@NotBlank @Email String email, @NotBlank @Size(max = 64) String password) {}
    public record Refresh(@NotBlank String refreshToken) {}
    public record Tokens(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {}
    public record RoleChange(@NotNull Role role) {}
    public record StatusChange(@NotNull Boolean enabled) {}
    public record NewCourse(@NotBlank @Size(max = 200) String title) {}
    public record CourseView(Long id, String title) {
        public static CourseView of(Course c) { return new CourseView(c.getId(), c.getTitle()); }
    }
    public record UserView(Long id, String name, String email, Role role, boolean enabled, boolean locked) {
        public static UserView of(User u) {
            return new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isEnabled(), u.isLocked());
        }
    }
}
