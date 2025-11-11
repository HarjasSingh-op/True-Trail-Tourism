package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.service.IChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements IChatService {

    private final ChatClient chatClient;

    @Override
    public Map<String, Object> getTrailRecommend(String prompt) {
        var chatResponse = chatClient.prompt()
                .system("You are TrailGuard, a Canadian satellite-powered hiking advisor.")
                .user(prompt)
                .call()
                .chatResponse();

        // Extract only the model’s output text
        String answer = chatResponse.getResult().getOutput().getText();

        return Map.of("answer", answer);
    }
}
