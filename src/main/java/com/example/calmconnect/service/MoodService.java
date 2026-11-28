package com.example.calmconnect.service;

import com.example.calmconnect.dto.MoodRequest;
import com.example.calmconnect.dto.MoodResponse;
import com.example.calmconnect.entity.AppUser;
import com.example.calmconnect.entity.MoodEntry;
import com.example.calmconnect.repository.MoodEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MoodService {

    private final MoodEntryRepository moodRepository;
    private final UserLookup userLookup;
    private final Clock clock;

    public MoodService(MoodEntryRepository moodRepository, UserLookup userLookup, Clock clock) {
        this.moodRepository = moodRepository;
        this.userLookup = userLookup;
        this.clock = clock;
    }

    @Transactional
    public MoodResponse log(String email, MoodRequest req) {
        AppUser user = userLookup.require(email);

        MoodEntry entry = new MoodEntry();
        entry.setUser(user);
        entry.setMoodScore(req.moodScore());
        String note = req.note() == null ? "" : req.note().trim();
        entry.setNote(note.isEmpty() ? null : note);
        entry.setLoggedAt(LocalDateTime.now(clock));   // set by the server, never trusted from the client

        return MoodResponse.from(moodRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<MoodResponse> history(String email) {
        AppUser user = userLookup.require(email);
        return moodRepository.findTop100ByUserIdOrderByLoggedAtDesc(user.getId()).stream()
                .map(MoodResponse::from)
                .toList();
    }
}
