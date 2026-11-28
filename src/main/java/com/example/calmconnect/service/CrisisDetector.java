package com.example.calmconnect.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Looks for words and phrases that may mean the person is thinking about harming themselves.
 * It is deliberately cautious: it is better to show helplines when they were not needed
 * than to miss someone who needed them. A few Hindi/Marathi phrases written in English letters are included.
 */
@Component
public class CrisisDetector {

    private static final List<String> PHRASES = List.of(
            "suicid",                       // suicide, suicidal
            "kill myself", "killing myself", "end my life", "ending my life", "take my own life",
            "want to die", "wanna die", "wish i was dead", "wish i were dead", "better off dead",
            "better off without me", "don't want to live", "dont want to live", "do not want to live",
            "no reason to live", "not worth living", "can't go on", "cant go on", "end it all",
            "hurt myself", "harm myself", "self harm", "self-harm", "selfharm",
            "cut myself", "cutting myself", "overdose",
            // Hinglish
            "khudkushi", "marna chahta", "marna chahti", "mar jana chahta", "mar jana chahti",
            "jeena nahi chahta", "jeena nahi chahti", "jeene ka mann nahi", "zindagi khatam");

    public boolean isCrisis(String message) {
        if (message == null) {
            return false;
        }
        String text = message.toLowerCase(Locale.ROOT)
                .replace('\u2019', '\'')      // typographic apostrophe -> normal one
                .replaceAll("\\s+", " ");
        for (String phrase : PHRASES) {
            if (text.contains(phrase)) {
                return true;
            }
        }
        return false;
    }
}
