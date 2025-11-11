package com.duytoan.imajicoffee.openai.config;

import com.duytoan.imajicoffee.openai.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        ChatOptions chatOptions = ChatOptions.builder().model("gpt-4.1-mini").maxTokens(500).temperature(0.8).build();
        return chatClientBuilder.defaultOptions(chatOptions).defaultAdvisors(List.of(new SimpleLoggerAdvisor(), new TokenUsageAuditAdvisor())).defaultSystem("""
                You are TrailGuard, a Canadian satellite-powered hiking advisor.
                """).defaultUser("How can you help me?").build();
    }
}
