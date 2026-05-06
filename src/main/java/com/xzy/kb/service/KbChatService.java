package com.xzy.kb.service;

import com.xzy.kb.vo.ChatRequestVO;
import com.xzy.kb.vo.ChatResponseVO;
import com.xzy.kb.vo.ApiKeyCheckVO;

public interface KbChatService {

    /**
     * 执行 RAG 问答：问题向量化、检索 topK、拼接 prompt、调用模型生成答案。
     */
    ChatResponseVO chat(ChatRequestVO request);

    /**
     * 直接调用聊天模型问答，不检索知识库。
     */
    ChatResponseVO directChat(ChatRequestVO request);

    ApiKeyCheckVO checkApiKey();
}
