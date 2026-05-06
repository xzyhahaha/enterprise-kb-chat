package com.xzy.kb.llm;

/**
 * Chat completion result with model and token accounting.
 */
public record ChatCompletion(String content, String model, TokenUsage usage) {
}
