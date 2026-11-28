package com.example.calmconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One row per user per week. The unique constraint on (user_id, week_start) means the summary
 * for a week can only exist once, so re-running the job simply refreshes it.
 */
@Entity
@Table(name = "weekly_summary",
       uniqueConstraints = @UniqueConstraint(
               name = "uk_weekly_summary_user_week",
               columnNames = {"user_id", "week_start"}))
public class WeeklySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    // Named explicitly so the unique constraint above can refer to it reliably
    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;   // always a Monday

    @Column(nullable = false)
    private LocalDate weekEnd;     // the Sunday of that week

    @Column(nullable = false)
    private int entryCount;

    @Column(nullable = false)
    private double averageMood;

    // Day with the highest / lowest average mood. Null when fewer than two different days were logged.
    private LocalDate bestDay;
    private LocalDate hardestDay;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    public Long getId() { return id; }

    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }

    public LocalDate getWeekStart() { return weekStart; }
    public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }

    public LocalDate getWeekEnd() { return weekEnd; }
    public void setWeekEnd(LocalDate weekEnd) { this.weekEnd = weekEnd; }

    public int getEntryCount() { return entryCount; }
    public void setEntryCount(int entryCount) { this.entryCount = entryCount; }

    public double getAverageMood() { return averageMood; }
    public void setAverageMood(double averageMood) { this.averageMood = averageMood; }

    public LocalDate getBestDay() { return bestDay; }
    public void setBestDay(LocalDate bestDay) { this.bestDay = bestDay; }

    public LocalDate getHardestDay() { return hardestDay; }
    public void setHardestDay(LocalDate hardestDay) { this.hardestDay = hardestDay; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
