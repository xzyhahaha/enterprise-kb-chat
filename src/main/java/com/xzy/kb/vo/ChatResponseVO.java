package com.xzy.kb.vo;

import java.util.List;

/**
 * 问答接口响应对象，包含模型答案和引用来源。
 */
public class ChatResponseVO {

    private String answer;
    private List<ReferenceVO> references;
    private String provider;
    private String model;
    private int promptTokens;
    private int completionTokens;
    private int totalTokens;

    public ChatResponseVO() {
    }

    public ChatResponseVO(String answer, List<ReferenceVO> references) {
        this.answer = answer;
        this.references = references;
    }

    public ChatResponseVO(
            String answer,
            List<ReferenceVO> references,
            String provider,
            String model,
            int promptTokens,
            int completionTokens,
            int totalTokens) {
        this.answer = answer;
        this.references = references;
        this.provider = provider;
        this.model = model;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = totalTokens;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<ReferenceVO> getReferences() {
        return references;
    }

    public void setReferences(List<ReferenceVO> references) {
        this.references = references;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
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
