package com.xzy.kb.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.xzy.kb.config.LlmProperties;
import com.xzy.kb.exception.BusinessException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * OpenAI-compatible LLM client.
 */
@Service
public class OpenAiCompatibleLlmClient implements LlmClient {

    private final LlmProperties properties;

    public OpenAiCompatibleLlmClient(LlmProperties properties) {
        this.properties = properties;
    }

    @Override
    public String provider() {
        return properties.getProvider();
    }

    @Override
    public String chatModel() {
        return properties.getChatModel();
    }

    @Override
    public String embeddingModel() {
        return properties.getEmbeddingModel();
    }

    @Override
    public List<Double> embed(String text) {
        return embedBatch(List.of(text)).get(0);
    }

    @Override
    public List<List<Double>> embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            throw new BusinessException("待向量化文本不能为空");
        }
        if (texts.stream().anyMatch(text -> !StringUtils.hasText(text))) {
            throw new BusinessException("待向量化文本不能为空");
        }

        try {
            JsonNode root = client()
                    .post()
                    .uri("/embeddings")
                    .body(new EmbeddingRequest(properties.getEmbeddingModel(), embeddingInput(texts)))
                    .retrieve()
                    .body(JsonNode.class);

            JsonNode data = root == null ? null : root.path("data");
            if (data == null || !data.isArray() || data.size() != texts.size()) {
                throw new BusinessException("Embedding 接口返回格式不正确");
            }

            List<List<Double>> vectors = new ArrayList<>(data.size());
            for (JsonNode item : data) {
                JsonNode embedding = item.path("embedding");
                if (!embedding.isArray()) {
                    throw new BusinessException("Embedding 接口返回格式不正确");
                }
                List<Double> vector = new ArrayList<>(embedding.size());
                for (JsonNode node : embedding) {
                    vector.add(node.asDouble());
                }
                vectors.add(vector);
            }
            return vectors;
        } catch (RestClientException ex) {
            throw new BusinessException("调用 Embedding 接口失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public ChatCompletion chat(List<ChatMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            throw new BusinessException("聊天消息不能为空");
        }
        try {
            JsonNode root = chatCompletion(messages, properties.getTemperature(), properties.getMaxTokens());

            String content = root == null
                    ? null
                    : root.path("choices").path(0).path("message").path("content").asText(null);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("Chat 接口返回内容为空");
            }
            return new ChatCompletion(content, responseModel(root), usage(root));
        } catch (RestClientException ex) {
            throw new BusinessException("调用 Chat 接口失败：" + ex.getMessage(), ex);
        }
    }

    @Override
    public LlmApiKeyCheckResult checkApiKey() {
        if (!StringUtils.hasText(properties.getApiKey())) {
            return LlmApiKeyCheckResult.unavailable(
                    "未配置模型 API Key，请设置环境变量 DASHSCOPE_API_KEY 或 application-pro.yml",
                    properties.getProvider(),
                    properties.getBaseUrl(),
                    properties.getChatModel());
        }

        try {
            embed("ping");
            JsonNode root = chatCompletion(List.of(new ChatMessage("user", "ping")), 0.0, 1);
            return LlmApiKeyCheckResult.available(
                    "API Key 可用，Chat 和 Embedding 均可调用",
                    properties.getProvider(),
                    properties.getBaseUrl(),
                    responseModel(root),
                    usage(root));
        } catch (BusinessException | RestClientException ex) {
            return LlmApiKeyCheckResult.unavailable(
                    "API Key 检测失败：" + ex.getMessage(),
                    properties.getProvider(),
                    properties.getBaseUrl(),
                    properties.getChatModel());
        }
    }

    private JsonNode chatCompletion(List<ChatMessage> messages, double temperature, int maxTokens) {
        return client()
                .post()
                .uri("/chat/completions")
                .body(new ChatRequest(properties.getChatModel(), messages, temperature, maxTokens))
                .retrieve()
                .body(JsonNode.class);
    }

    private String responseModel(JsonNode root) {
        if (root == null) {
            return properties.getChatModel();
        }
        return root.path("model").asText(properties.getChatModel());
    }

    private TokenUsage usage(JsonNode root) {
        JsonNode usage = root == null ? null : root.path("usage");
        if (usage == null || usage.isMissingNode() || usage.isNull()) {
            return TokenUsage.empty();
        }
        return new TokenUsage(
                usage.path("prompt_tokens").asInt(0),
                usage.path("completion_tokens").asInt(0),
                usage.path("total_tokens").asInt(0));
    }

    private RestClient client() {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new BusinessException("未配置模型 API Key，请设置环境变量 DASHSCOPE_API_KEY 或 application-pro.yml");
        }
        String baseUrl = StringUtils.trimTrailingCharacter(properties.getBaseUrl(), '/');
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    private Object embeddingInput(List<String> texts) {
        return texts.size() == 1 ? texts.get(0) : texts;
    }

    private record EmbeddingRequest(String model, Object input) {
    }

    private record ChatRequest(String model, List<ChatMessage> messages, double temperature, int max_tokens) {
    }
}
