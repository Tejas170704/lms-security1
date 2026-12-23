package com.lms.security.controller;

import com.lms.security.dto.Dtos.*;
import com.lms.security.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService courses;
    private final UserService users;
    public CourseController(CourseService courses, UserService users) { this.courses = courses; this.users = users; }

    @GetMapping("/me") @PreAuthorize("isAuthenticated()")
    public UserView me(Principal p) { return users.me(p.getName()); }
    @GetMapping("/courses") @PreAuthorize("isAuthenticated()")
    public List<CourseView> all() { return courses.all(); }
    @PostMapping("/courses") @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public CourseView create(@Valid @RequestBody NewCourse c) { return courses.create(c.title()); }
    @DeleteMapping("/courses/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { courses.delete(id); }
}
