package com.stadium.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration for the reactive WebClient used to call the Gemini API.
 * Uses non-blocking I/O for efficient API communication.
 */
@Configuration
public class WebClientConfig {

    @Value("${gemini.api.timeout-seconds:30}")
    private int timeoutSeconds;

    /**
     * Creates a pre-configured WebClient bean for Gemini API calls.
     * Sets a base URL and reasonable response buffer size.
     *
     * @return configured WebClient instance
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer ->
                    // Allow up to 2MB response (Gemini responses can be large)
                    configurer.defaultCodecs().maxInMemorySize(2 * 1024 * 1024)
                )
                .build();
    }
}
