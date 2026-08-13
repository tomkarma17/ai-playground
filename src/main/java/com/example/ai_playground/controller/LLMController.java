package com.example.ai_playground.controller;

import com.example.ai_playground.llm.LLMService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class LLMController {

    private final LLMService llmService;

    public LLMController(LLMService llmService) {
        this.llmService = llmService;
    }

    @GetMapping("/llm")
    public ResponseEntity llm(@RequestParam String prompt) throws Exception {
        return ResponseEntity.ok(llmService.prompt(prompt));
    }

    @GetMapping(value = "/llm/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseBodyEmitter streamLlm(@RequestParam String prompt) {
        ResponseBodyEmitter emitter = new ResponseBodyEmitter(60_000L);

        Thread.ofVirtual().start(() -> {
            try {
                llmService.streamResponse(prompt,
                        token -> {
                            try {
                                emitter.send(token);
                            } catch (Exception e) {
                                // client disconnected or send failed - ignore and let stream end
                            }
                        },
                        emitter::complete,
                        emitter::completeWithError
                );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

}
