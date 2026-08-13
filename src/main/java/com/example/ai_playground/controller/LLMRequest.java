package com.example.ai_playground.controller;

import java.util.List;

public record LLMRequest(String model, List<LLMRequestMessage> messages, boolean stream) { }
