package com.stadium.controller;

import com.stadium.dto.ChatRequest;
import com.stadium.dto.ChatResponse;
import com.stadium.service.GeminiService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for AI chat functionality.
 *
 * <p>Exposes a single endpoint {@code POST /api/chat} that accepts a user
 * message and returns an AI-generated response from the Gemini model.</p>
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final GeminiService geminiService;

    public ChatController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    /**
     * Processes a chat message and returns an AI-generated response.
     *
     * <p>The request body is validated using Bean Validation. If validation fails,
     * Spring returns a 400 Bad Request automatically.</p>
     *
     * @param request the validated chat request
     * @return 200 OK with ChatResponse, or 400/500 on error
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("Chat request received - userType: {}, language: {}",
                request.getUserType(), request.getLanguage());

        ChatResponse response = geminiService.chat(request);

        if (!response.isSuccess()) {
            log.warn("Chat request returned error: {}", response.getError());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint for the chat service.
     *
     * @return simple status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("StadiumAI chat service is running");
    }
}
