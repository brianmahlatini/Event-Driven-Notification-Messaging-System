package com.example.notification.auth;

import com.example.notification.auth.AuthDtos.AuthResponse;
import com.example.notification.auth.AuthDtos.LoginRequest;
import com.example.notification.auth.AuthDtos.RegisterRequest;
import com.example.notification.auth.AuthDtos.UserResponse;
import com.example.notification.security.JwtService;
import com.example.notification.security.Role;
import com.example.notification.security.UserEntity;
import com.example.notification.security.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        UserEntity user = new UserEntity();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(resolveRegistrationRole(request.requestedRole()));
        users.save(user);

        return authResponse(user);
    }

    private Role resolveRegistrationRole(Role requestedRole) {
        boolean adminExists = users.existsByRole(Role.ADMIN);
        if (!adminExists) {
            return requestedRole == null ? Role.ADMIN : requestedRole;
        }
        if (requestedRole == Role.ADMIN) {
            throw new IllegalArgumentException("Admin registration is closed because an admin account already exists");
        }
        return Role.USER;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserEntity user = users.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        return authResponse(user);
    }

    public UserResponse toResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    private AuthResponse authResponse(UserEntity user) {
        return new AuthResponse(jwtService.createToken(user), toResponse(user));
    }
}
