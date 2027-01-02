package com.wxcdxmn.aiassistant.service;

import com.wxcdxmn.aiassistant.model.AskResult;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 本地知识库服务：文档切片入库 + 检索增强问答（RAG）。
 * 流程：检索出最相关的片段 -> 作为上下文资料交给模型 -> 返回回答和参考片段。
 */
@Service
public class KnowledgeService {

    private static final int TOP_K = 3;

    private final VectorStore vectorStore;
    private final ChatService chatService;

    public KnowledgeService(VectorStore vectorStore, ChatService chatService) {
        this.vectorStore = vectorStore;
        this.chatService = chatService;
    }

    public int ingest(String text) {
        List<Document> documents = TextChunker.chunk(text).stream()
                .map(chunk -> Document.builder()
                        .text(chunk)
                        .metadata(Map.of("source", "user-doc"))
                        .build())
                .toList();
        vectorStore.add(documents);
        return documents.size();
    }

    public AskResult ask(String question, String chatId) {
        List<Document> hits = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(TOP_K).build());

        if (hits.isEmpty()) {
            return new AskResult("本地知识库中没有找到相关内容，请先导入文档。", List.of());
        }

        StringBuilder context = new StringBuilder();
        for (Document doc : hits) {
            context.append(doc.getText()).append("\n\n");
        }

        String answer = chatService.chat(
                "请根据以下资料回答问题，如果资料不足以回答，请明确说明资料不足。\n\n【资料】\n"
                        + context + "【问题】" + question,
                chatId);

        List<AskResult.Source> sources = hits.stream()
                .map(doc -> new AskResult.Source(
                        doc.getText(),
                        doc.getScore() != null ? doc.getScore() : 0))
                .toList();

        return new AskResult(answer, sources);
    }
}
