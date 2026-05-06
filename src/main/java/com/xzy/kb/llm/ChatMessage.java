package com.xzy.kb.llm;

/**
 * OpenAI 兼容 chat/completions 消息格式。
 */
public record ChatMessage(String role, String content) {
}
