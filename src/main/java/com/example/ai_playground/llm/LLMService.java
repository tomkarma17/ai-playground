package com.example.ai_playground.llm;

import com.example.ai_playground.controller.LLMRequest;
import com.example.ai_playground.controller.LLMRequestMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

@Service
public class LLMService {

    private final LLMClient llmClient;

    public LLMService(LLMClient llmClient) {
        this.llmClient = llmClient;
    }

    public String prompt(String prompt) throws Exception {
        return llmClient.prompt(prompt);
    }

    public void streamResponse(String prompt,
                               Consumer<String> onToken,
                               Runnable onComplete,
                               Consumer<Exception> onError) {
        LLMRequest request = new LLMRequest(
                "llama3.2",
                List.of(new LLMRequestMessage("user", prompt)),
                true
        );

        llmClient.streamTokens(request, onToken, onComplete, onError);
    }

}
