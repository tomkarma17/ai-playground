package com.example.ai_playground.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(LangchainProperties.class)
public class LangchainConfig {

    private final LangchainProperties properties;

    public LangchainConfig(LangchainProperties properties) {
        this.properties = properties;
    }

    @Bean
    public ChatModel chatModel() {
        return OllamaChatModel.builder()
                .baseUrl(properties.baseUrl())
                .modelName(properties.model())
                .temperature(Double.parseDouble(properties.temperature()))
                .build();
    }

    @Bean
    public StreamingChatModel streamingChatModel() {
        return OllamaStreamingChatModel.builder()
                .baseUrl(properties.baseUrl())
                .modelName(properties.model())
                .temperature(Double.parseDouble(properties.temperature()))
                .timeout(Duration.ofSeconds(60))
                .build();
    }

}