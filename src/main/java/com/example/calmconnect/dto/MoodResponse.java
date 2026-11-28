package com.example.calmconnect.dto;

import com.example.calmconnect.entity.MoodEntry;

import java.time.LocalDateTime;

public record MoodResponse(Long id, int moodScore, String label, String note, LocalDateTime loggedAt) {

    public static MoodResponse from(MoodEntry e) {
        return new MoodResponse(e.getId(), e.getMoodScore(), labelFor(e.getMoodScore()), e.getNote(), e.getLoggedAt());
    }

    public static String labelFor(int score) {
        return switch (score) {
            case 1 -> "Very low";
            case 2 -> "Low";
            case 3 -> "Okay";
            case 4 -> "Good";
            case 5 -> "Great";
            default -> "Unknown";
        };
    }
}
