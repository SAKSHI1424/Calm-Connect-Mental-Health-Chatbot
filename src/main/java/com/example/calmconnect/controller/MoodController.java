package com.example.calmconnect.controller;

import com.example.calmconnect.dto.MoodRequest;
import com.example.calmconnect.dto.MoodResponse;
import com.example.calmconnect.service.MoodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moods")
public class MoodController {

    private final MoodService moodService;

    public MoodController(MoodService moodService) {
        this.moodService = moodService;
    }

    @PostMapping
    public ResponseEntity<MoodResponse> log(@Valid @RequestBody MoodRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moodService.log(auth.getName(), req));
    }

    // Mood history of the logged-in user only, newest first
    @GetMapping
    public List<MoodResponse> history(Authentication auth) {
        return moodService.history(auth.getName());
    }
}
