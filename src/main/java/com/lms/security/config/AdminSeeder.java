package com.lms.security.config;

import com.lms.security.entity.Role;
import com.lms.security.entity.*;
import com.lms.security.repository.UserRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {
    @Bean
    CommandLineRunner seedAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin.email}") String email, @Value("${app.admin.password}") String password) {
        return args -> {
            String e = email.trim().toLowerCase(Locale.ROOT);
            if (!e.isEmpty() && !password.isEmpty() && users.findByEmail(e).isEmpty())
                users.save(new User("Administrator", e, encoder.encode(password), Role.ADMIN));
        };
    }
}
