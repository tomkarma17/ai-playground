package com.example.ai_playground.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "langchain.ollama")
public record LangchainProperties(String baseUrl, String model, String temperature) { }
