package com.lms.security.controller;

import com.lms.security.dto.Dtos.*;
import com.lms.security.service.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserService users;
    public AdminController(UserService users) { this.users = users; }

    @GetMapping
    public List<UserView> all() { return users.all(); }
    @PutMapping("/{id}/role")
    public UserView role(@PathVariable("id") Long id, @Valid @RequestBody RoleChange r, Principal p) {
        return users.changeRole(id, r.role(), p.getName());
    }
    @PutMapping("/{id}/status")
    public UserView status(@PathVariable("id") Long id, @Valid @RequestBody StatusChange r, Principal p) {
        return users.changeStatus(id, r.enabled(), p.getName());
    }
}
