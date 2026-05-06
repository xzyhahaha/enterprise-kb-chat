package com.xzy.kb.llm;

import java.util.List;

/**
 * 大模型能力抽象接口。
 * 默认实现接入阿里云百炼，后续可新增 OpenAI、DeepSeek、豆包等实现。
 */
public interface LlmClient {

    String provider();

    String chatModel();

    String embeddingModel();

    /**
     * 将文本转换为 embedding 向量。
     */
    List<Double> embed(String text);

    /**
     * Batch texts into a single embedding request when the provider supports it.
     */
    default List<List<Double>> embedBatch(List<String> texts) {
        return texts.stream().map(this::embed).toList();
    }

    /**
     * 根据消息列表调用聊天模型。
     */
    ChatCompletion chat(List<ChatMessage> messages);

    /**
     * 检测当前配置的 API Key 是否能调用聊天模型。
     */
    LlmApiKeyCheckResult checkApiKey();
}
