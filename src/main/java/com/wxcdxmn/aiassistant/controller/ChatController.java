package com.wxcdxmn.aiassistant.controller;

import com.wxcdxmn.aiassistant.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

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
}
