package com.example.ai_playground.springai.config;

import com.example.ai_playground.springai.tools.SpringAiTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * To do: Finish implementation
 */
@Configuration
public class SpringAiConfig {

    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ChatMemory chatMemory,
                                 SpringAiTools springAiTools) {
        return builder
                .defaultSystem("You are an expert Spring Boot and Java Cloud Developer assistant.")
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory, "abc", 10))
                .defaultTools(springAiTools)
                .build();
    }

}