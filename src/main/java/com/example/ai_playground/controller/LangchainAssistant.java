package com.example.ai_playground.controller;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import reactor.core.publisher.Flux;

@AiService
public interface LangchainAssistant {

    @SystemMessage("You are a helpful AI assistant.")
    String chat(@UserMessage String prompt);

    Flux<String> streamChatFlux(@UserMessage String prompt);

}
