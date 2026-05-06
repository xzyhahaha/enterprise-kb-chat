package com.xzy.kb.llm;

/**
 * Result of checking whether the configured API key can call the chat model.
 */
public record LlmApiKeyCheckResult(
        boolean available,
        String message,
        String provider,
        String baseUrl,
        String model,
        TokenUsage usage) {

    public static LlmApiKeyCheckResult available(
            String message,
            String provider,
            String baseUrl,
            String model,
            TokenUsage usage) {
        return new LlmApiKeyCheckResult(true, message, provider, baseUrl, model, usage);
    }

    public static LlmApiKeyCheckResult unavailable(
            String message,
            String provider,
            String baseUrl,
            String model) {
        return new LlmApiKeyCheckResult(false, message, provider, baseUrl, model, TokenUsage.empty());
    }
}
