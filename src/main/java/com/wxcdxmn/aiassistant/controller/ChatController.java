package com.wxcdxmn.aiassistant.controller;

import com.wxcdxmn.aiassistant.model.ChatSummary;
import com.wxcdxmn.aiassistant.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 对话接口入口
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/sync")
    public String chatSync(@RequestParam String message,
                           @RequestParam(required = false, defaultValue = "default") String chatId) {
        return chatService.chat(message, chatId);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String message,
                                   @RequestParam(required = false, defaultValue = "default") String chatId) {
        return chatService.chatStream(message, chatId);
    }

    @GetMapping("/history")
    public List<MessageView> history(@RequestParam(required = false, defaultValue = "default") String chatId) {
        return chatService.getHistory(chatId).stream()
                .map(msg -> new MessageView(msg.getMessageType().getValue(), msg.getText()))
                .toList();
    }

    @DeleteMapping("/memory")
    public String clearMemory(@RequestParam(required = false, defaultValue = "default") String chatId) {
        chatService.clearMemory(chatId);
        return "已清空会话记忆: " + chatId;
    }

    @GetMapping("/summary")
    public ResponseEntity<?> summary(@RequestParam(required = false, defaultValue = "default") String chatId) {
        ChatSummary summary = chatService.summarize(chatId);
        if (summary == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("当前会话暂无对话记录");
        }
        return ResponseEntity.ok(summary);
    }

    public record MessageView(String role, String content) {
    }
}
