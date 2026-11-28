package com.example.calmconnect.repository;

import com.example.calmconnect.entity.MoodEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MoodEntryRepository extends JpaRepository<MoodEntry, Long> {

    // Newest first, capped at 100 rows so the history page stays fast
    List<MoodEntry> findTop100ByUserIdOrderByLoggedAtDesc(Long userId);

    // One user's entries between [from, to). Used to build a weekly summary.
    @Query("select m from MoodEntry m where m.user.id = :userId and m.loggedAt >= :from and m.loggedAt < :to order by m.loggedAt")
    List<MoodEntry> findInRange(@Param("userId") Long userId,
                                @Param("from") LocalDateTime from,
                                @Param("to") LocalDateTime to);

    // Ids of every user who logged at least one mood in the period. The scheduled job loops over these.
    @Query("select distinct m.user.id from MoodEntry m where m.loggedAt >= :from and m.loggedAt < :to")
    List<Long> findUserIdsWithEntries(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
