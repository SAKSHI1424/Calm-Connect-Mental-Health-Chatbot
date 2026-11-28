package com.example.calmconnect.service;

import com.example.calmconnect.entity.AppUser;
import com.example.calmconnect.exception.ApiException;
import com.example.calmconnect.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Finds the logged-in user from the email stored in the token. Shared by several services. */
@Component
public class UserLookup {

    private final AppUserRepository userRepository;

    public UserLookup(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser require(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required"));
    }
}
