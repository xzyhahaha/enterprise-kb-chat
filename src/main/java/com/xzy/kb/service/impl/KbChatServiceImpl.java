package com.xzy.kb.service.impl;

import com.xzy.kb.config.KbProperties;
import com.xzy.kb.exception.BusinessException;
import com.xzy.kb.llm.ChatCompletion;
import com.xzy.kb.llm.ChatMessage;
import com.xzy.kb.llm.LlmClient;
import com.xzy.kb.llm.TokenUsage;
import com.xzy.kb.service.KbChatService;
import com.xzy.kb.service.RetrievedChunk;
import com.xzy.kb.service.VectorSearchService;
import com.xzy.kb.vo.ApiKeyCheckVO;
import com.xzy.kb.vo.ChatRequestVO;
import com.xzy.kb.vo.ChatResponseVO;
import com.xzy.kb.vo.ReferenceVO;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class KbChatServiceImpl implements KbChatService {

    private final LlmClient llmClient;
    private final VectorSearchService vectorSearchService;
    private final KbProperties kbProperties;

    public KbChatServiceImpl(
            LlmClient llmClient,
            VectorSearchService vectorSearchService,
            KbProperties kbProperties) {
        this.llmClient = llmClient;
        this.vectorSearchService = vectorSearchService;
        this.kbProperties = kbProperties;
    }

    @Override
    public ChatResponseVO chat(ChatRequestVO request) {
        String question = normalizeQuestion(request);
        List<Double> queryVector = llmClient.embed(question);
        List<RetrievedChunk> chunks = vectorSearchService.search(queryVector, kbProperties.getRetrieveTopK());
        if (chunks.isEmpty()) {
            return new ChatResponseVO(
                    "知识库中暂无可用内容，无法基于内部文档回答。",
                    List.of(),
                    "local",
                    "knowledge-base-rule",
                    0,
                    0,
                    0);
        }

        ChatCompletion completion = llmClient.chat(List.of(
                new ChatMessage("system", systemPrompt()),
                new ChatMessage("user", userPrompt(question, chunks))));
        List<ReferenceVO> references = chunks.stream().map(ReferenceVO::from).toList();
        TokenUsage usage = completion.usage() == null ? TokenUsage.empty() : completion.usage();
        return new ChatResponseVO(
                completion.content(),
                references,
                llmClient.provider(),
                completion.model(),
                usage.promptTokens(),
                usage.completionTokens(),
                usage.totalTokens());
    }

    @Override
    public ChatResponseVO directChat(ChatRequestVO request) {
        String question = normalizeQuestion(request);
        ChatCompletion completion = llmClient.chat(List.of(
                new ChatMessage("system", directSystemPrompt()),
                new ChatMessage("user", question)));
        TokenUsage usage = completion.usage() == null ? TokenUsage.empty() : completion.usage();
        return new ChatResponseVO(
                completion.content(),
                List.of(),
                llmClient.provider(),
                completion.model(),
                usage.promptTokens(),
                usage.completionTokens(),
                usage.totalTokens());
    }

    @Override
    public ApiKeyCheckVO checkApiKey() {
        return ApiKeyCheckVO.from(llmClient.checkApiKey());
    }

    private String normalizeQuestion(ChatRequestVO request) {
        if (request == null || !StringUtils.hasText(request.getQuestion())) {
            throw new BusinessException("问题不能为空");
        }
        return request.getQuestion().trim();
    }

    private String systemPrompt() {
        return """
                你是企业内部知识库问答助手。
                只能基于用户提供的“参考资料”回答问题。
                如果参考资料不足以回答，请明确说明“根据当前知识库资料无法确定”。
                回答使用中文，尽量简洁，并在答案中标注引用编号，例如：[1]。
                """;
    }

    private String directSystemPrompt() {
        return """
                你是一个通用 AI 问答助手。
                不要假装已经检索企业知识库，也不要编造内部文档来源。
                如果问题涉及实时信息、内部资料或你无法确定的事实，请明确说明限制。
                默认使用中文回答，保持清晰、直接、可执行。
                """;
    }

    private String userPrompt(String question, List<RetrievedChunk> chunks) {
        StringBuilder builder = new StringBuilder();
        builder.append("参考资料：\n");
        for (int i = 0; i < chunks.size(); i++) {
            RetrievedChunk chunk = chunks.get(i);
            builder.append('[').append(i + 1).append("] ")
                    .append("文档：").append(chunk.documentName())
                    .append("；片段：").append(chunk.chunkIndex())
                    .append("；相似度：").append(String.format("%.4f", chunk.score()))
                    .append('\n')
                    .append(chunk.content())
                    .append("\n\n");
        }
        builder.append("用户问题：").append(question);
        return builder.toString();
    }
}
