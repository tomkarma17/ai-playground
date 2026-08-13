package com.example.ai_playground.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/springai")
public class SpringAiLLMController {
    private final ChatClient chatClient;

    public SpringAiLLMController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    // 1. Standard Synchronous Call
    @GetMapping("/ai/generate")
    public String generate(@RequestParam(defaultValue = "Tell me a joke about Java") String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    // 2. Real-Time Token Streaming with Flux
    @GetMapping(value = "/ai/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(defaultValue = "Write a poem about Kubernetes") String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }

}
