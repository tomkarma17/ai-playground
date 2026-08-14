package com.example.ai_playground.llm.dto;

import java.util.List;

public record LLMRequest(String model, List<LLMRequestMessage> messages, boolean stream) { }
