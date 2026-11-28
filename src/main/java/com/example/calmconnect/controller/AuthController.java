package com.example.calmconnect.controller;

import com.example.calmconnect.dto.AuthResponse;
import com.example.calmconnect.dto.LoginRequest;
import com.example.calmconnect.dto.RegisterRequest;
import com.example.calmconnect.dto.UserResponse;
import com.example.calmconnect.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Registration successful"));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    // The identity comes from the token, so a user can only ever see their own details
    @GetMapping("/api/me")
    public UserResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }
}
