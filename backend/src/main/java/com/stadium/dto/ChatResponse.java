package com.stadium.dto;

/**
 * DTO representing the AI-generated chat response sent back to the frontend.
 */
public class ChatResponse {

    private String message;
    private String model;
    private boolean success;
    private String error;
    private long timestamp;

    public ChatResponse() {}

    // -- Builder --
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final ChatResponse obj = new ChatResponse();
        public Builder message(String v) { obj.message = v; return this; }
        public Builder model(String v) { obj.model = v; return this; }
        public Builder success(boolean v) { obj.success = v; return this; }
        public Builder error(String v) { obj.error = v; return this; }
        public Builder timestamp(long v) { obj.timestamp = v; return this; }
        public ChatResponse build() { return obj; }
    }

    /**
     * Creates a successful response.
     *
     * @param message the AI response text
     * @param model   the model name
     * @return a successful ChatResponse
     */
    public static ChatResponse success(String message, String model) {
        return ChatResponse.builder()
                .message(message)
                .model(model)
                .success(true)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * Creates an error response.
     *
     * @param error the error description
     * @return an error ChatResponse
     */
    public static ChatResponse error(String error) {
        return ChatResponse.builder()
                .success(false)
                .error(error)
                .message("I'm sorry, I encountered an issue. Please try again.")
                .timestamp(System.currentTimeMillis())
                .build();
    }

    // -- Getters & Setters --
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
