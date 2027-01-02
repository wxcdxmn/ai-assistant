package com.wxcdxmn.aiassistant.controller;

import com.wxcdxmn.aiassistant.model.AskResult;
import com.wxcdxmn.aiassistant.service.KnowledgeService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 本地知识库接口：文档导入与检索问答
 */
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping(value = "/ingest", consumes = MediaType.TEXT_PLAIN_VALUE)
    public Map<String, Object> ingest(@RequestBody String text) {
        int storedChunks = knowledgeService.ingest(text);
        return Map.of("storedChunks", storedChunks);
    }

    @GetMapping("/ask")
    public AskResult ask(@RequestParam String question,
                         @RequestParam(required = false, defaultValue = "default") String chatId) {
        return knowledgeService.ask(question, chatId);
    }
}
