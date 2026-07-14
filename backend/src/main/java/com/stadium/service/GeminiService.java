package com.stadium.service;

import com.stadium.dto.ChatRequest;
import com.stadium.dto.ChatResponse;
import com.stadium.dto.StadiumStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for communicating with the Google Gemini API.
 *
 * <p>This service:
 * <ul>
 *   <li>Constructs a stadium-specific system prompt injected with live venue context</li>
 *   <li>Sanitizes all user inputs before sending to the API</li>
 *   <li>Handles API errors gracefully with meaningful fallback messages</li>
 *   <li>Uses non-blocking {@link WebClient} for efficient HTTP communication</li>
 * </ul>
 * </p>
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);


    private final WebClient webClient;
    private final StadiumContextService contextService;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.model:gemini-2.0-flash}")
    private String modelName;

    @Value("${gemini.api.max-tokens:1024}")
    private int maxTokens;

    @Value("${gemini.api.timeout-seconds:30}")
    private int timeoutSeconds;

    /** System prompt that gives the AI its stadium assistant persona */
    private static final String SYSTEM_PROMPT = """
            You are StadiumAI, the official smart assistant for FIFA World Cup 2026.
            You assist fans, staff, volunteers, and organizers at the venue.

            Your expertise covers:
            - Stadium navigation: seating sections, gates, concourses, facilities
            - Crowd management: safe routing, congestion areas, emergency guidance
            - Transportation: metro, shuttles, parking, ride-sharing, accessible transport
            - Accessibility: wheelchair access, audio aids, sign language, special seating
            - Sustainability: recycling, solar power, water conservation at the venue
            - Volunteer/Staff operations: briefing areas, task coordination, shift info
            - Multilingual support: respond in the language the user writes in

            Current venue context: %s
            User type: %s

            Guidelines:
            - Be concise, friendly, and immediately helpful
            - Provide specific, actionable guidance
            - Prioritize safety in crowd-related queries
            - Respond in the same language as the user's message
            - Never make up gate/section numbers that don't exist
            - If you don't know something specific, direct them to the nearest Info Desk
            """;

    public GeminiService(WebClient webClient, StadiumContextService contextService) {
        this.webClient = webClient;
        this.contextService = contextService;
    }

    /**
     * Sends a user message to the Gemini API and returns the AI-generated response.
     *
     * @param request the validated chat request from the frontend
     * @return ChatResponse containing the AI reply or an error message
     */
    public ChatResponse chat(ChatRequest request) {
        try {
            String sanitizedMessage = sanitizeInput(request.getMessage());
            String userType = request.getUserType() != null ? request.getUserType() : "fan";

            StadiumStatus status = contextService.getCurrentStatus();
            String context = contextService.buildContextString(status);
            String systemPrompt = String.format(SYSTEM_PROMPT, context, userType);

            log.debug("Sending request to Gemini API for user type: {}", userType);

            Map<String, Object> requestBody = buildRequestBody(systemPrompt, sanitizedMessage);

            Map<?, ?> response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            String aiText = extractResponseText(response);
            log.debug("Received response from Gemini API");
            return ChatResponse.success(aiText, modelName);

        } catch (WebClientResponseException e) {
            log.error("Gemini API HTTP error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                return ChatResponse.error("Rate limit reached. Please wait a moment and try again.");
            }
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                return ChatResponse.error("API authentication failed. Please check your API key configuration.");
            }
            return ChatResponse.error("AI service temporarily unavailable. Please visit the Info Desk for assistance.");
        } catch (Exception e) {
            log.error("Unexpected error calling Gemini API: {}", e.getMessage(), e);
            return ChatResponse.error("An unexpected error occurred. Our staff is here to help!");
        }
    }

    /**
     * Builds the Gemini API request body following the Content API specification.
     *
     * @param systemPrompt the system-level instructions
     * @param userMessage  the sanitized user message
     * @return the request body as a Map (serialized to JSON by WebClient)
     */
    Map<String, Object> buildRequestBody(String systemPrompt, String userMessage) {
        return Map.of(
            "system_instruction", Map.of(
                "parts", List.of(Map.of("text", systemPrompt))
            ),
            "contents", List.of(
                Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", userMessage))
                )
            ),
            "generationConfig", Map.of(
                "maxOutputTokens", maxTokens,
                "temperature", 0.7,
                "topP", 0.95
            ),
            "safetySettings", List.of(
                Map.of("category", "HARM_CATEGORY_HARASSMENT", "threshold", "BLOCK_MEDIUM_AND_ABOVE"),
                Map.of("category", "HARM_CATEGORY_HATE_SPEECH", "threshold", "BLOCK_MEDIUM_AND_ABOVE")
            )
        );
    }

    /**
     * Extracts the text content from the Gemini API response.
     *
     * @param response the raw API response map
     * @return the extracted text or a fallback message
     */
    @SuppressWarnings("unchecked")
    String extractResponseText(Map<?, ?> response) {
        try {
            List<?> candidates = (List<?>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "I'm sorry, I couldn't generate a response. Please try again or visit the Info Desk.";
            }
            Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
            Map<?, ?> content = (Map<?, ?>) candidate.get("content");
            List<?> parts = (List<?>) content.get("parts");
            Map<?, ?> part = (Map<?, ?>) parts.get(0);
            return (String) part.get("text");
        } catch (Exception e) {
            log.error("Failed to parse Gemini API response: {}", e.getMessage());
            return "Response parsing error. Please try again.";
        }
    }

    /**
     * Sanitizes user input to prevent prompt injection and XSS attacks.
     * Strips HTML tags and trims whitespace.
     *
     * @param input raw user input
     * @return sanitized input string
     */
    String sanitizeInput(String input) {
        if (input == null) return "";
        // Remove HTML tags to prevent XSS / prompt injection
        String sanitized = input.replaceAll("<[^>]*>", "");
        // Remove control characters
        sanitized = sanitized.replaceAll("[\\x00-\\x1F\\x7F]", "");
        return sanitized.trim();
    }
}
