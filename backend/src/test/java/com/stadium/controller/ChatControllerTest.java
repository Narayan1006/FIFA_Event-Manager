package com.stadium.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stadium.dto.ChatRequest;
import com.stadium.dto.ChatResponse;
import com.stadium.service.GeminiService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link ChatController} using MockMvc.
 *
 * <p>Tests the HTTP layer including input validation, response codes,
 * and content types. The GeminiService is mocked to isolate controller logic.</p>
 */
@WebMvcTest(ChatController.class)
@DisplayName("ChatController Integration Tests")
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GeminiService geminiService;

    @Test
    @DisplayName("POST /api/chat should return 200 with valid request")
    void chat_validRequest_returns200() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("Where is Gate B?")
                .language("en")
                .userType("fan")
                .build();

        when(geminiService.chat(any(ChatRequest.class)))
                .thenReturn(ChatResponse.success("Gate B is on the north side.", "gemini-2.0-flash"));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Gate B is on the north side."))
                .andExpect(jsonPath("$.model").value("gemini-2.0-flash"));
    }

    @Test
    @DisplayName("POST /api/chat should return 400 when message is blank")
    void chat_blankMessage_returns400() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("")
                .userType("fan")
                .build();

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/chat should return 400 when message exceeds 500 characters")
    void chat_tooLongMessage_returns400() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("A".repeat(501))
                .userType("fan")
                .build();

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/chat should return 400 with invalid user type")
    void chat_invalidUserType_returns400() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("Where is the bathroom?")
                .userType("hacker")
                .build();

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/chat/health should return 200")
    void health_returns200() throws Exception {
        mockMvc.perform(get("/api/chat/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("StadiumAI chat service is running"));
    }

    @Test
    @DisplayName("POST /api/chat with only message (optional fields absent) should return 200")
    void chat_onlyMessage_returns200() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("What time does the match start?")
                .build();

        when(geminiService.chat(any(ChatRequest.class)))
                .thenReturn(ChatResponse.success("The match starts at 8 PM.", "gemini-2.0-flash"));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
