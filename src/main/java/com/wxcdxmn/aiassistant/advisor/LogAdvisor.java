package com.wxcdxmn.aiassistant.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

/**
 * 对话日志拦截器：记录发送给模型的提示词与最终回复
 */
@Slf4j
public class LogAdvisor implements CallAdvisor, StreamAdvisor {

    @Override
    public String getName() {
        return "LogAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private ChatClientRequest logRequest(ChatClientRequest request) {
        log.info("[AI Request] {}", request.prompt().getInstructions());
        return request;
    }

    private void logResponse(ChatClientResponse response) {
        if (response.chatResponse() != null && response.chatResponse().getResult() != null) {
            log.info("[AI Response] {}", response.chatResponse().getResult().getOutput().getText());
        }
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {
        logRequest(chatClientRequest);
        ChatClientResponse response = chain.nextCall(chatClientRequest);
        logResponse(response);
        return response;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {
        logRequest(chatClientRequest);
        Flux<ChatClientResponse> stream = chain.nextStream(chatClientRequest);
        return new ChatClientMessageAggregator().aggregateChatClientResponse(stream, this::logResponse);
    }
}
