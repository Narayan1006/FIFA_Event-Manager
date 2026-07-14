package com.stadium.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO representing an incoming chat request from the frontend.
 * All fields are validated to prevent injection and abuse.
 */
public class ChatRequest {

    /** The user's message. Limited to 500 chars to prevent token abuse. */
    @NotBlank(message = "Message cannot be empty")
    @Size(max = 500, message = "Message must not exceed 500 characters")
    private String message;

    /** ISO 639-1 language code for the desired response language. */
    @Pattern(regexp = "^[a-z]{2}(-[A-Z]{2})?$",
             message = "Language must be a valid ISO 639-1 code (e.g., en, es, fr, ar, pt)")
    private String language;

    /**
     * Type of user making the request.
     * Accepted values: fan, staff, volunteer, organizer
     */
    @Pattern(regexp = "^(fan|staff|volunteer|organizer)$",
             message = "User type must be one of: fan, staff, volunteer, organizer")
    private String userType;

    public ChatRequest() {}

    public ChatRequest(String message, String language, String userType) {
        this.message = message;
        this.language = language;
        this.userType = userType;
    }

    // -- Builder --
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final ChatRequest obj = new ChatRequest();
        public Builder message(String v) { obj.message = v; return this; }
        public Builder language(String v) { obj.language = v; return this; }
        public Builder userType(String v) { obj.userType = v; return this; }
        public ChatRequest build() { return obj; }
    }

    // -- Getters & Setters --
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}
