package com.example.calmconnect.dto;

import com.example.calmconnect.entity.WeeklySummary;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SummaryResponse(
        Long id,
        LocalDate weekStart,
        LocalDate weekEnd,
        int entryCount,
        double averageMood,
        LocalDate bestDay,
        LocalDate hardestDay,
        String message,
        LocalDateTime generatedAt) {

    public static SummaryResponse from(WeeklySummary s) {
        return new SummaryResponse(s.getId(), s.getWeekStart(), s.getWeekEnd(), s.getEntryCount(),
                s.getAverageMood(), s.getBestDay(), s.getHardestDay(), s.getMessage(), s.getGeneratedAt());
    }
}
