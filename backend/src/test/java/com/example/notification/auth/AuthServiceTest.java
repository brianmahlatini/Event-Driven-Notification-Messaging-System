package com.example.notification.auth;

import com.example.notification.auth.AuthDtos.RegisterRequest;
import com.example.notification.security.Role;
import com.example.notification.security.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceTest {
    @Autowired
    AuthService authService;

    @Autowired
    UserRepository users;

    @Test
    void firstRegisteredUserBecomesAdminThenOthersBecomeUsers() {
        authService.register(new RegisterRequest("Admin", "admin@example.com", "password123", Role.ADMIN));
        authService.register(new RegisterRequest("User", "user@example.com", "password123", Role.USER));

        assertThat(users.findByEmailIgnoreCase("admin@example.com").orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        assertThat(users.findByEmailIgnoreCase("user@example.com").orElseThrow().getRole()).isEqualTo(Role.USER);
    }
}
