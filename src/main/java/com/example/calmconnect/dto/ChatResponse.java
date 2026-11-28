package com.example.calmconnect.dto;

import java.util.List;

/**
 * reply      the chatbot's text
 * tips       small wellness suggestions (empty for crisis replies)
 * crisis     true when a crisis keyword was detected
 * helplines  filled only when crisis is true
 */
public record ChatResponse(String reply, List<String> tips, boolean crisis, List<Helpline> helplines) {}
