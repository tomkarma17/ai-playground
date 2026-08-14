package com.example.ai_playground.langchain.config;

import com.example.ai_playground.langchain.assistants.LangchainAssistant;
import com.example.ai_playground.langchain.tools.DateTimeAndWeatherTools;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.service.AiServices;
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

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        System.out.println("Creating ChatMemoryProvider");
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)
                .build();
    }

    @Bean
    public LangchainAssistant langChainAssistant(
            ChatModel chatModel,
            StreamingChatModel streamingChatModel,
            ChatMemoryProvider memoryProvider,
            DateTimeAndWeatherTools dateTimeAndWeatherTools) {

        return AiServices.builder(LangchainAssistant.class)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)
                .chatMemoryProvider(memoryProvider)
                .tools(dateTimeAndWeatherTools)
                .build();
    }

}