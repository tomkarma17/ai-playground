package com.example.ai_playground.llm.service;

import com.example.ai_playground.llm.dto.LLMRequest;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class GeminiLLMClient implements LLMClient {

    @Override
    public String prompt(String prompt) throws Exception {
        throw new UnsupportedOperationException();
    }

    @Override
    public void streamTokens(LLMRequest request, Consumer<String> onToken, Runnable onComplete, Consumer<Exception> onError) {
        throw new UnsupportedOperationException();
    }

}
