package com.example.calmconnect.controller;

import com.example.calmconnect.dto.ChatRequest;
import com.example.calmconnect.dto.ChatResponse;
import com.example.calmconnect.dto.Helpline;
import com.example.calmconnect.service.ChatbotService;
import com.example.calmconnect.service.Helplines;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ChatController {

    private final ChatbotService chatbotService;

    public ChatController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    // Requires login. The message is answered and forgotten: nothing from the chat is saved.
    @PostMapping("/api/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest req) {
        return chatbotService.respond(req.message());
    }

    // Public on purpose: anyone must be able to see helplines, even when not logged in
    @GetMapping("/api/helplines")
    public List<Helpline> helplines() {
        return Helplines.ALL;
    }
}
