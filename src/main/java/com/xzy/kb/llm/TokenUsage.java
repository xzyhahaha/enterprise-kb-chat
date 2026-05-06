package com.xzy.kb.llm;

/**
 * Chat completion token usage returned by an OpenAI-compatible API.
 */
public record TokenUsage(int promptTokens, int completionTokens, int totalTokens) {

    public static TokenUsage empty() {
        return new TokenUsage(0, 0, 0);
    }
}
