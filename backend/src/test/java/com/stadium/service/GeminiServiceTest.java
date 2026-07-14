package com.stadium.service;

import com.stadium.dto.ChatRequest;
import com.stadium.dto.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GeminiService}.
 *
 * <p>Uses Mockito subclass mock maker for Java 26 compatibility (inline mock maker
 * has strict bytecode restrictions in newer JDK versions).</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GeminiService Unit Tests")
class GeminiServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private StadiumContextService contextService;

    @InjectMocks
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(geminiService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(geminiService, "apiUrl", "https://test.googleapis.com");
        ReflectionTestUtils.setField(geminiService, "modelName", "gemini-2.0-flash");
        ReflectionTestUtils.setField(geminiService, "maxTokens", 1024);
        ReflectionTestUtils.setField(geminiService, "timeoutSeconds", 30);
    }

    // ── Input Sanitization Tests ─────────────────────────────────────────────

    @Test
    @DisplayName("sanitizeInput should strip HTML tags")
    void sanitizeInput_shouldStripHtmlTags() {
        String result = geminiService.sanitizeInput("<b>Hello</b>");
        // HTML tags are stripped; text content is preserved
        assertThat(result).isEqualTo("Hello");
        assertThat(result).doesNotContain("<b>");
        assertThat(result).doesNotContain("</b>");
    }

    @Test
    @DisplayName("sanitizeInput should trim whitespace")
    void sanitizeInput_shouldTrimWhitespace() {
        String result = geminiService.sanitizeInput("  Where is Gate B?  ");
        assertThat(result).isEqualTo("Where is Gate B?");
    }

    @Test
    @DisplayName("sanitizeInput should handle null input")
    void sanitizeInput_shouldHandleNull() {
        String result = geminiService.sanitizeInput(null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("sanitizeInput should remove control characters")
    void sanitizeInput_shouldRemoveControlCharacters() {
        String result = geminiService.sanitizeInput("Hello\u0000World\u001F");
        assertThat(result).isEqualTo("HelloWorld");
    }

    // ── Request Body Tests ───────────────────────────────────────────────────

    @Test
    @DisplayName("buildRequestBody should include system instruction")
    void buildRequestBody_shouldIncludeSystemInstruction() {
        Map<String, Object> body = geminiService.buildRequestBody("System prompt", "User message");
        assertThat(body).containsKey("system_instruction");
        assertThat(body).containsKey("contents");
        assertThat(body).containsKey("generationConfig");
        assertThat(body).containsKey("safetySettings");
    }

    @Test
    @DisplayName("buildRequestBody should set user role correctly")
    @SuppressWarnings("unchecked")
    void buildRequestBody_shouldSetUserRole() {
        Map<String, Object> body = geminiService.buildRequestBody("System", "Hello");
        List<?> contents = (List<?>) body.get("contents");
        Map<?, ?> contentEntry = (Map<?, ?>) contents.get(0);
        assertThat(contentEntry.get("role")).isEqualTo("user");
    }

    // ── Response Extraction Tests ────────────────────────────────────────────

    @Test
    @DisplayName("extractResponseText should parse valid Gemini response")
    void extractResponseText_shouldParseValidResponse() {
        Map<String, Object> mockResponse = Map.of(
            "candidates", List.of(
                Map.of("content", Map.of(
                    "parts", List.of(Map.of("text", "Gate B is on the north side of the stadium."))))
            )
        );

        String result = geminiService.extractResponseText(mockResponse);
        assertThat(result).isEqualTo("Gate B is on the north side of the stadium.");
    }

    @Test
    @DisplayName("extractResponseText should handle empty candidates gracefully")
    void extractResponseText_shouldHandleEmptyCandidates() {
        Map<String, Object> mockResponse = Map.of("candidates", List.of());
        String result = geminiService.extractResponseText(mockResponse);
        assertThat(result).contains("couldn't generate a response");
    }

    // ── ChatResponse Factory Tests ───────────────────────────────────────────

    @Test
    @DisplayName("ChatResponse.success should return success=true with message")
    void chatResponseSuccess_shouldSetSuccessTrue() {
        ChatResponse response = ChatResponse.success("AI reply", "gemini-2.0-flash");
        assertTrue(response.isSuccess());
        assertThat(response.getMessage()).isEqualTo("AI reply");
        assertThat(response.getModel()).isEqualTo("gemini-2.0-flash");
        assertThat(response.getTimestamp()).isPositive();
    }

    @Test
    @DisplayName("ChatResponse.error should return success=false with error message")
    void chatResponseError_shouldSetSuccessFalse() {
        ChatResponse response = ChatResponse.error("API unavailable");
        assertFalse(response.isSuccess());
        assertThat(response.getError()).isEqualTo("API unavailable");
        assertThat(response.getMessage()).isNotBlank();
    }
}
