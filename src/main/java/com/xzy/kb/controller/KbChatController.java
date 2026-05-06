package com.xzy.kb.controller;

import com.xzy.kb.common.ResultVO;
import com.xzy.kb.service.KbChatService;
import com.xzy.kb.vo.ApiKeyCheckVO;
import com.xzy.kb.vo.ChatRequestVO;
import com.xzy.kb.vo.ChatResponseVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 知识库问答接口。
 */
@RestController
@RequestMapping("/api/kb")
public class KbChatController {

    private final KbChatService chatService;

    public KbChatController(KbChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * RAG 问答入口：先检索知识库，再调用大模型生成回答。
     */
    @PostMapping("/chat")
    public ResultVO<ChatResponseVO> chat(@RequestBody ChatRequestVO request) {
        return ResultVO.success(chatService.chat(request));
    }

    /**
     * 直接 AI 问答入口：跳过知识库检索，直接调用聊天模型。
     */
    @PostMapping("/direct-chat")
    public ResultVO<ChatResponseVO> directChat(@RequestBody ChatRequestVO request) {
        return ResultVO.success(chatService.directChat(request));
    }

    /**
     * 检测当前配置的 API Key 是否可用。
     */
    @GetMapping("/api-key/check")
    public ResultVO<ApiKeyCheckVO> checkApiKey() {
        return ResultVO.success(chatService.checkApiKey());
    }
}
