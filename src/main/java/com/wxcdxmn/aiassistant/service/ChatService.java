package com.wxcdxmn.aiassistant.service;

import com.wxcdxmn.aiassistant.advisor.LogAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * AI 对话业务逻辑：支持按会话 ID 隔离的多轮对话与流式回复
 */
@Service
public class ChatService {

    private static final String DEFAULT_SYSTEM = "你是一个简洁、专业的 AI 助手，回答尽量准确直接。";
    private static final int MEMORY_WINDOW_SIZE = 20;

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(MEMORY_WINDOW_SIZE)
                .build();

        this.chatClient = chatClientBuilder
                .defaultSystem(DEFAULT_SYSTEM)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new LogAdvisor()
                )
                .build();
    }

    public String chat(String message, String chatId) {
        return chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }

    public Flux<String> chatStream(String message, String chatId) {
        return chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }
}
