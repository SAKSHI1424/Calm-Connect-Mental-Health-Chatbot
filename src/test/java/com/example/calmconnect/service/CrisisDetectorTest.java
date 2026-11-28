package com.example.calmconnect.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrisisDetectorTest {

    private final CrisisDetector detector = new CrisisDetector();

    @Test
    void detectsClearCrisisPhrases() {
        assertTrue(detector.isCrisis("I want to die"));
        assertTrue(detector.isCrisis("I keep thinking about suicide"));
        assertTrue(detector.isCrisis("i might hurt myself tonight"));
        assertTrue(detector.isCrisis("marna chahti hu"));
    }

    @Test
    void ignoresNormalMessages() {
        assertFalse(detector.isCrisis("I am stressed about my exam"));
        assertFalse(detector.isCrisis("I had a good day"));
        assertFalse(detector.isCrisis("hello"));
    }

    @Test
    void ignoresCaseAndHandlesCurlyApostrophe() {
        assertTrue(detector.isCrisis("I DON\u2019T WANT TO LIVE"));
        assertTrue(detector.isCrisis("  Kill   Myself "));
    }

    @Test
    void nullAndEmptyAreNotCrisis() {
        assertFalse(detector.isCrisis(null));
        assertFalse(detector.isCrisis(""));
    }
}
