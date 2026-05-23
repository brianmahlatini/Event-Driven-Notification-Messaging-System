package com.example.notification.auth;

import com.example.notification.auth.AuthDtos.AuthResponse;
import com.example.notification.auth.AuthDtos.LoginRequest;
import com.example.notification.auth.AuthDtos.RegisterRequest;
import com.example.notification.auth.AuthDtos.UserResponse;
import com.example.notification.security.UserEntity;
import com.example.notification.security.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserRepository users;

    public AuthController(AuthService authService, UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    @PostMapping("/register")
    AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    UserResponse me(@AuthenticationPrincipal com.example.notification.security.UserPrincipal principal) {
        UserEntity user = users.findByEmailIgnoreCase(principal.getUsername()).orElseThrow();
        return authService.toResponse(user);
    }
}
