package com.example.ai_playground.llm.service;

import com.example.ai_playground.llm.dto.LLMRequest;

import java.util.function.Consumer;

public interface LLMClient {
    /**
     * Sends a prompt to the LLM and returns the response.
     */
    String prompt(String prompt) throws Exception;

    /**
     * Stream tokens from the LLM for the given request.
     * Implementations must call onToken for each token, onComplete when finished,
     * and onError on failure.
     */
    void streamTokens(LLMRequest request,
                      Consumer<String> onToken,
                      Runnable onComplete,
                      Consumer<Exception> onError);
}
