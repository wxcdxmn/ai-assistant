package com.wxcdxmn.aiassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * AI 对话业务逻辑
 * 第一版先实现基础单轮问答，后续补充会话记忆和提示词角色管理
 */
@Service
public class ChatService {

    private static final String DEFAULT_SYSTEM = "你是一个简洁、专业的 AI 助手，回答尽量准确直接。";

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem(DEFAULT_SYSTEM)
                .build();
    }

    public String chat(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
