package com.example.calmconnect.service;

import com.example.calmconnect.repository.MoodEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * The "automated" part of the weekly summary.
 *  - Every Monday at 08:00 (see app.summary.cron) it builds last week's summary for every user who logged a mood.
 *  - It also runs once when the app starts, so a summary is not missed if the app was switched off on Monday morning.
 * Running it again is harmless: SummaryService updates the existing row instead of adding a duplicate.
 */
@Component
public class WeeklySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeeklySummaryScheduler.class);

    private final SummaryService summaryService;
    private final MoodEntryRepository moodRepository;
    private final Clock clock;

    public WeeklySummaryScheduler(SummaryService summaryService, MoodEntryRepository moodRepository, Clock clock) {
        this.summaryService = summaryService;
        this.moodRepository = moodRepository;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.summary.cron}", zone = "${app.timezone}")
    public void weeklyJob() {
        generateLastWeekSummaries();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void catchUpOnStartup() {
        generateLastWeekSummaries();
    }

    private void generateLastWeekSummaries() {
        LocalDate thisMonday = SummaryService.startOfWeek(LocalDate.now(clock));
        LocalDate lastMonday = thisMonday.minusWeeks(1);

        List<Long> userIds = moodRepository.findUserIdsWithEntries(
                lastMonday.atStartOfDay(), thisMonday.atStartOfDay());

        int done = 0;
        for (Long userId : userIds) {
            try {
                summaryService.generateForWeek(userId, lastMonday);   // each user is its own transaction
                done++;
            } catch (Exception e) {
                log.warn("Could not build the summary for user {}: {}", userId, e.getMessage());
            }
        }
        log.info("Weekly summaries: {} built for the week starting {}", done, lastMonday);
    }
}
