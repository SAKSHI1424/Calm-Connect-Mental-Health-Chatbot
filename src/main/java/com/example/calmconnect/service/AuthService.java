package com.example.calmconnect.service;

import com.example.calmconnect.dto.AuthResponse;
import com.example.calmconnect.dto.LoginRequest;
import com.example.calmconnect.dto.RegisterRequest;
import com.example.calmconnect.dto.UserResponse;
import com.example.calmconnect.entity.AppUser;
import com.example.calmconnect.exception.ApiException;
import com.example.calmconnect.repository.AppUserRepository;
import com.example.calmconnect.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserLookup userLookup;
    private final Clock clock;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, UserLookup userLookup, Clock clock) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userLookup = userLookup;
        this.clock = clock;
    }

    @Transactional
    public void register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        userRepository.save(new AppUser(
                req.name().trim(),
                email,
                passwordEncoder.encode(req.password()),   // hash before saving
                LocalDateTime.now(clock)));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        AppUser user = userRepository.findByEmail(req.email().trim().toLowerCase()).orElse(null);

        // Same message for "no such user" and "wrong password" so nobody can discover which emails exist
        if (user == null || !passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new AuthResponse(jwtService.generateToken(user), user.getName(), user.getEmail());
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        AppUser user = userLookup.require(email);
        return new UserResponse(user.getName(), user.getEmail());
    }
}
