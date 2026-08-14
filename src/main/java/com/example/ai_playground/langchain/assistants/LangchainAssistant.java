package com.example.ai_playground.langchain.assistants;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;

public interface LangchainAssistant {

    @SystemMessage("You are a helpful AI assistant.")
    String chat(@MemoryId String sessionId, @UserMessage String prompt);

    TokenStream streamChat(@MemoryId String sessionId, @UserMessage String prompt);

}
