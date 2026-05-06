package com.xzy.kb.vo;

import com.xzy.kb.llm.LlmApiKeyCheckResult;
import com.xzy.kb.llm.TokenUsage;

/**
 * API Key availability check result returned to the frontend.
 */
public class ApiKeyCheckVO {

    private boolean available;
    private String message;
    private String provider;
    private String baseUrl;
    private String model;
    private int promptTokens;
    private int completionTokens;
    private int totalTokens;

    public static ApiKeyCheckVO from(LlmApiKeyCheckResult result) {
        ApiKeyCheckVO vo = new ApiKeyCheckVO();
        vo.setAvailable(result.available());
        vo.setMessage(result.message());
        vo.setProvider(result.provider());
        vo.setBaseUrl(result.baseUrl());
        vo.setModel(result.model());
        TokenUsage usage = result.usage() == null ? TokenUsage.empty() : result.usage();
        vo.setPromptTokens(usage.promptTokens());
        vo.setCompletionTokens(usage.completionTokens());
        vo.setTotalTokens(usage.totalTokens());
        return vo;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(int promptTokens) {
        this.promptTokens = promptTokens;
    }

    public int getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(int completionTokens) {
        this.completionTokens = completionTokens;
    }

    public int getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(int totalTokens) {
        this.totalTokens = totalTokens;
    }
}
