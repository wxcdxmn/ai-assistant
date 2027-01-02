package com.wxcdxmn.aiassistant.config;

import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RAG 相关配置：embedding 模型复用本地 Ollama 的 OpenAI 兼容接口，
 * 不占用 DeepSeek 对话通道；向量存储使用内存版 SimpleVectorStore。
 */
@Configuration
public class RagConfig {

    @Bean("assistantEmbeddingModel")
    public EmbeddingModel assistantEmbeddingModel(
            @Value("${assistant.rag.base-url:http://localhost:11434}") String baseUrl,
            @Value("${assistant.rag.embedding-model:bge-m3}") String embeddingModel) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey("ollama")
                .build();
        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .model(embeddingModel)
                .build();
        return new OpenAiEmbeddingModel(openAiApi, MetadataMode.EMBED, options);
    }

    @Bean
    public VectorStore vectorStore(@Qualifier("assistantEmbeddingModel") EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
