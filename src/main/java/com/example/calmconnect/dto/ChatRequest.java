package com.example.calmconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Please type a message")
        @Size(max = 1000, message = "Message is too long")
        String message) {}
