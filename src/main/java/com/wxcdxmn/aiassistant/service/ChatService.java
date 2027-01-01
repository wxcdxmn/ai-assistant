package com.wxcdxmn.aiassistant.service;

import com.wxcdxmn.aiassistant.advisor.LogAdvisor;
import com.wxcdxmn.aiassistant.model.ChatSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * AI 对话业务逻辑：支持按会话 ID 隔离的多轮对话、流式回复、会话历史管理与摘要
 */
@Service
public class ChatService {

    private static final String DEFAULT_SYSTEM = "你是一个简洁、专业的 AI 助手，回答尽量准确直接。";
    private static final int MEMORY_WINDOW_SIZE = 20;

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatMemory = MessageWindowChatMemory.builder()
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

    public List<Message> getHistory(String chatId) {
        return chatMemory.get(chatId);
    }

    public void clearMemory(String chatId) {
        chatMemory.clear(chatId);
    }

    public ChatSummary summarize(String chatId) {
        List<Message> history = chatMemory.get(chatId);
        if (history.isEmpty()) {
            return null;
        }

        StringBuilder dialogue = new StringBuilder();
        for (Message msg : history) {
            dialogue.append(msg.getMessageType().getValue())
                    .append(": ")
                    .append(msg.getText())
                    .append('\n');
        }

        return chatClient.prompt()
                .system("请根据给定的对话记录生成简短摘要，提炼不超过 5 个关键词。")
                .user(dialogue.toString())
                .call()
                .entity(ChatSummary.class);
    }
}
