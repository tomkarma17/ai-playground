package com.example.ai_playground.langchain.controller;

import com.example.ai_playground.langchain.assistants.LangchainAssistant;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/langchain")
public class LangchainLLMController {

    private final ChatModel chatModel;
    private final StreamingChatModel streamingChatModel;
    private final LangchainAssistant langchainAssistant;

    public LangchainLLMController(final ChatModel chatModel, final StreamingChatModel streamingChatModel, final LangchainAssistant langchainAssistant) {
        this.chatModel = chatModel;
        this.streamingChatModel = streamingChatModel;
        this.langchainAssistant = langchainAssistant;
    }

    @GetMapping("/generate")
    public String generate(@RequestParam(defaultValue = "Tell me a joke about Java") String prompt) {
        return chatModel.chat(prompt);
    }

    @GetMapping("/generate/messages")
    public String generateWithMessages(@RequestParam(defaultValue = "Tell me a joke about Java") String prompt) {
        SystemMessage systemMessage = new SystemMessage("You are a helpful assistant.");
        UserMessage userMessage = new UserMessage(prompt);
        return chatModel.chat(systemMessage, userMessage).aiMessage().text();
    }

    @GetMapping("/generate/assistant")
    public String generateWithAssistant(
            @RequestParam String sessionId,
            @RequestParam(defaultValue = "Tell me a joke about Java") String prompt) {
        return langchainAssistant.chat(sessionId, prompt);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChatFlux(@RequestParam(defaultValue = "Write a poem about Kubernetes") String prompt) {
        return Flux.create(sink -> {
            streamingChatModel.chat(prompt, new StreamingChatResponseHandler() {

                @Override
                public void onPartialResponse(String partialResponse) {
                    sink.next(partialResponse);
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse) {
                    sink.complete();
                }

                @Override
                public void onError(Throwable error) {
                    sink.error(error);
                }
            });
        });
    }

    @GetMapping(value = "/stream/assistant", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChatFluxWithAssistant(
            @RequestParam String sessionId,
            @RequestParam(defaultValue = "Write a poem about Kubernetes") String prompt) {
        return Flux.create(emitter -> {
            langchainAssistant.streamChat(sessionId, prompt)
                    .onPartialResponse(emitter::next)
                    .onCompleteResponse(response -> emitter.complete())
                    .onError(emitter::error)
                    .start();
        });
    }

}