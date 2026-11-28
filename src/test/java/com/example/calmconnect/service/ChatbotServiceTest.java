package com.example.calmconnect.service;

import com.example.calmconnect.dto.ChatResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatbotServiceTest {

    private final ChatbotService chatbot = new ChatbotService(new CrisisDetector());

    @Test
    void crisisMessageReturnsHelplinesAndNoTips() {
        ChatResponse r = chatbot.respond("I want to kill myself");
        assertTrue(r.crisis());
        assertFalse(r.helplines().isEmpty());
        assertTrue(r.tips().isEmpty());
    }

    @Test
    void anxiousMessageGetsSupportAndThreeTips() {
        ChatResponse r = chatbot.respond("I feel so anxious today");
        assertFalse(r.crisis());
        assertEquals(3, r.tips().size());
        assertTrue(r.helplines().isEmpty());
    }

    @Test
    void feelingsAreCheckedBeforeGreetings() {
        // contains "hi" (a greeting) and "anxious"; the feeling must win
        ChatResponse r = chatbot.respond("hi, I feel anxious");
        assertEquals(3, r.tips().size());
    }

    @Test
    void greetingHasNoTips() {
        ChatResponse r = chatbot.respond("hello");
        assertFalse(r.crisis());
        assertTrue(r.tips().isEmpty());
        assertFalse(r.reply().isBlank());
    }

    @Test
    void keywordsMatchWholeWordsOnly() {
        // "hi" must not match inside "this" or "which"
        ChatResponse r = chatbot.respond("this which");
        assertTrue(r.tips().isEmpty());
        assertFalse(r.reply().isBlank());
    }

    @Test
    void negatedFeelingGoesToSadness() {
        ChatResponse r = chatbot.respond("I am not good");
        assertTrue(r.tips().size() > 0);
    }

    @Test
    void unknownMessageGetsGentleFallback() {
        ChatResponse r = chatbot.respond("blah blah");
        assertFalse(r.crisis());
        assertTrue(r.tips().isEmpty());
        assertFalse(r.reply().isBlank());
    }
}
