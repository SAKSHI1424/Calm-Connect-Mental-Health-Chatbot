package com.example.calmconnect.service;

import com.example.calmconnect.dto.SummaryResponse;
import com.example.calmconnect.entity.AppUser;
import com.example.calmconnect.entity.MoodEntry;
import com.example.calmconnect.entity.WeeklySummary;
import com.example.calmconnect.exception.ApiException;
import com.example.calmconnect.repository.AppUserRepository;
import com.example.calmconnect.repository.MoodEntryRepository;
import com.example.calmconnect.repository.WeeklySummaryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class SummaryService {

    private final MoodEntryRepository moodRepository;
    private final WeeklySummaryRepository summaryRepository;
    private final AppUserRepository userRepository;
    private final UserLookup userLookup;
    private final Clock clock;

    public SummaryService(MoodEntryRepository moodRepository, WeeklySummaryRepository summaryRepository,
                          AppUserRepository userRepository, UserLookup userLookup, Clock clock) {
        this.moodRepository = moodRepository;
        this.summaryRepository = summaryRepository;
        this.userRepository = userRepository;
        this.userLookup = userLookup;
        this.clock = clock;
    }

    /** The Monday of the week that contains the given date. */
    public static LocalDate startOfWeek(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    @Transactional(readOnly = true)
    public List<SummaryResponse> list(String email) {
        AppUser user = userLookup.require(email);
        return summaryRepository.findByUserIdOrderByWeekStartDesc(user.getId()).stream()
                .map(SummaryResponse::from)
                .toList();
    }

    /** Button on the dashboard: build (or refresh) the summary for the current week so far. */
    @Transactional
    public SummaryResponse generateCurrentWeek(String email) {
        AppUser user = userLookup.require(email);
        LocalDate weekStart = startOfWeek(LocalDate.now(clock));
        return SummaryResponse.from(generateForWeek(user.getId(), weekStart));
    }

    /**
     * The core of the weekly summary. Used by the scheduled job (for last week, for every user)
     * and by the dashboard button (for this week, for one user).
     * It creates the row, or updates it if one already exists for that user and week, so running it twice is safe.
     */
    @Transactional
    public WeeklySummary generateForWeek(Long userId, LocalDate weekStart) {
        LocalDateTime from = weekStart.atStartOfDay();
        LocalDateTime to = weekStart.plusDays(7).atStartOfDay();

        List<MoodEntry> entries = moodRepository.findInRange(userId, from, to);
        if (entries.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Log at least one mood this week first");
        }

        double average = entries.stream().mapToInt(MoodEntry::getMoodScore).average().orElse(0);
        average = Math.round(average * 10.0) / 10.0;

        // Average mood for each calendar day that has entries (TreeMap keeps the days sorted)
        Map<LocalDate, Double> perDay = entries.stream().collect(Collectors.groupingBy(
                e -> e.getLoggedAt().toLocalDate(),
                TreeMap::new,
                Collectors.averagingInt(MoodEntry::getMoodScore)));

        LocalDate bestDay = null;
        LocalDate hardestDay = null;
        if (perDay.size() >= 2) {
            Map.Entry<LocalDate, Double> best = Collections.max(perDay.entrySet(), Map.Entry.comparingByValue());
            Map.Entry<LocalDate, Double> worst = Collections.min(perDay.entrySet(), Map.Entry.comparingByValue());
            if (!best.getValue().equals(worst.getValue())) {   // if every day was equal there is no best or hardest day
                bestDay = best.getKey();
                hardestDay = worst.getKey();
            }
        }

        WeeklySummary summary = summaryRepository.findByUserIdAndWeekStart(userId, weekStart)
                .orElseGet(WeeklySummary::new);
        summary.setUser(userRepository.getReferenceById(userId));
        summary.setWeekStart(weekStart);
        summary.setWeekEnd(weekStart.plusDays(6));
        summary.setEntryCount(entries.size());
        summary.setAverageMood(average);
        summary.setBestDay(bestDay);
        summary.setHardestDay(hardestDay);
        summary.setMessage(messageFor(average));
        summary.setGeneratedAt(LocalDateTime.now(clock));
        return summaryRepository.save(summary);
    }

    private static String messageFor(double average) {
        if (average >= 4.0) {
            return "You had a bright week. Notice what helped you and try to repeat it.";
        }
        if (average >= 3.0) {
            return "A mixed week with ups and downs, which is completely normal. Small habits like a walk or regular sleep can help steady things.";
        }
        if (average >= 2.0) {
            return "This looks like a heavy week. Be gentle with yourself, and consider talking to a friend or someone you trust.";
        }
        return "This looks like a really hard week. You don't have to carry it alone. Please consider talking to someone you trust or a counsellor. "
             + "If things feel overwhelming, the Tele-MANAS helpline (14416) is free and open 24 hours.";
    }
}
