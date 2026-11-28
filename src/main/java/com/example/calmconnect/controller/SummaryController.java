package com.example.calmconnect.controller;

import com.example.calmconnect.dto.SummaryResponse;
import com.example.calmconnect.service.SummaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/summaries")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    // Saved weekly summaries, newest week first
    @GetMapping
    public List<SummaryResponse> list(Authentication auth) {
        return summaryService.list(auth.getName());
    }

    // Builds (or refreshes) the summary for the current week so far
    @PostMapping("/generate-current-week")
    public ResponseEntity<SummaryResponse> generateCurrentWeek(Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(summaryService.generateCurrentWeek(auth.getName()));
    }
}
