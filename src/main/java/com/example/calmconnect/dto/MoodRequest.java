package com.example.calmconnect.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MoodRequest(
        @NotNull(message = "Please choose how you feel")
        @Min(value = 1, message = "Mood must be between 1 and 5")
        @Max(value = 5, message = "Mood must be between 1 and 5")
        Integer moodScore,

        @Size(max = 500, message = "Note must be at most 500 characters")
        String note) {}
