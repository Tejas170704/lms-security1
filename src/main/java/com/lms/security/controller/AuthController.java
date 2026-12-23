package com.lms.security.controller;

import com.lms.security.dto.Dtos.*;
import com.lms.security.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserView register(@Valid @RequestBody Register r) { return auth.register(r); }
    @PostMapping("/login")
    public Tokens login(@Valid @RequestBody Login r) { return auth.login(r); }
    @PostMapping("/refresh")
    public Tokens refresh(@Valid @RequestBody Refresh r) { return auth.refresh(r.refreshToken()); }
    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody Refresh r) { auth.logout(r.refreshToken()); }
}
