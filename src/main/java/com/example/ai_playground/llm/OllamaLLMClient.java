package com.example.ai_playground.llm;

import com.example.ai_playground.controller.LLMRequest;
import com.example.ai_playground.tools.weather.WeatherRequest;
import com.example.ai_playground.tools.weather.WeatherTool;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

@Component
@Primary
public class OllamaLLMClient implements LLMClient {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String model = "llama3.2";
    private static final String endpoint = "http://localhost:11434/v1/chat/completions";
    private static final String apiKey = "ollama";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .executor(Executors.newVirtualThreadPerTaskExecutor())
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final WeatherTool weatherTool;

    public OllamaLLMClient(WeatherTool weatherTool) {
        this.weatherTool = weatherTool;
    }

    /**
     * This endpoint currently has problems that if the tool is not required it doesn't function properly
     * Left as it is for now, as moving onto abstractions which may automatically fix this behaviour
     */
    @Override
    public String prompt(String prompt) throws Exception {
        // 1. Send initial prompt, with tools
        // LLM Prompt - Base
        ObjectNode requestPayload = objectMapper.createObjectNode();
        requestPayload.put("model", model);
        requestPayload.put("tool_choice", "auto");
        requestPayload.put("stream", false);

        // LLM Prompt - User prompt
        ArrayNode messages = requestPayload.putArray("messages");

        messages.addObject()
                .put("role", "system")
                .put("content", "You are a helpful assistant with access to tools. " +
                        "ONLY call a tool if the user's prompt explicitly requests information that requires it. " +
                        "For general greetings, chit-chat, or questions you can answer directly, respond normally without calling any tools.");

        messages.addObject()
                .put("role", "user")
                .put("content", prompt);
        //.put("content", "What is the weather like in London right now?");

        // LLM Prompt - Tools
        ArrayNode tools = requestPayload.putArray("tools");
        ObjectNode weatherFunction = tools.addObject();
        weatherFunction.put("type", "function");

        ObjectNode functionObj = weatherFunction.putObject("function");
        functionObj.put("name", "get_current_weather");
        functionObj.put("description", "Get current weather for a given city location");

        ObjectNode params = functionObj.putObject("parameters");
        params.put("type", "object");
        ObjectNode props = params.putObject("properties");

        props.putObject("location")
                .put("type", "string")
                .put("description", "The city name, e.g. London, Paris");
        props.putObject("unit")
                .put("type", "string")
                .put("enum", objectMapper.createArrayNode().add("celsius").add("fahrenheit"));

        params.putArray("required").add("location");
        String jsonResponse = sendRequest(requestPayload.toString());
        JsonNode responseObject = objectMapper.readTree(jsonResponse);

        JsonNode choiceMessage = responseObject.path("choices").get(0).path("message");

        if (choiceMessage.has("tool_calls") && !choiceMessage.path("tool_calls").isEmpty()) {
            // 2. Extract tool call details
            JsonNode toolCall = choiceMessage.path("tool_calls").get(0);
            String callId = toolCall.path("id").asText("call_123");
            JsonNode function = toolCall.path("function");
            String toolName = function.path("name").asText();
            String toolArgsJson = function.path("arguments").asText();

            System.out.printf("2. Model requested tool execution: %s(%s)%n", toolName, toolArgsJson);

            // 3. Call the tool (e.g., weather service)
            String toolResult = "";
            if ("get_current_weather".equals(toolName)) {
                WeatherRequest weatherRequest = objectMapper.readValue(toolArgsJson, WeatherRequest.class);
                toolResult = weatherTool.getCurrentWeather(weatherRequest);
                System.out.println("3. Local Java method executed. Result: " + toolResult);
            }

            // 4. Send the tool's response back to the LLM
            messages.add(choiceMessage);

            // Append tool execution response message
            ObjectNode toolResultMessage = messages.addObject();
            toolResultMessage.put("role", "tool");
            toolResultMessage.put("tool_call_id", callId);
            toolResultMessage.put("content", toolResult);

            System.out.println("4. Sending tool output back to model for final answer...");
            String finalJsonResponse = sendRequest(requestPayload.toString());
            JsonNode finalRoot = objectMapper.readTree(finalJsonResponse);

            String finalAnswer = finalRoot.path("choices").get(0).path("message").path("content").asText();
            System.out.println("\n--- Final Model Answer ---");
            System.out.println(finalAnswer);
            return finalAnswer;
        } else {
            System.out.println("Model answered without calling any tools:");
            System.out.println(choiceMessage.path("content").asText());
            return choiceMessage.path("content").asText();
        }
    }

    @Override
    public void streamTokens(LLMRequest request,
                             Consumer<String> onToken,
                             Runnable onComplete,
                             Consumer<Exception> onError) {
        // Run the blocking HTTP + streaming on a virtual thread so it doesn't block servlet threads
        Thread.ofVirtual().start(() -> {
            try {
                String requestBody = objectMapper.writeValueAsString(request);

                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(endpoint))
                        .header("Content-Type", "application/json")
                        .header("Accept", "text/event-stream")
                        .header("Authorization", "Bearer " + apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build();

                HttpResponse<java.util.stream.Stream<String>> response =
                        httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofLines());

                if (response.statusCode() != 200) {
                    onError.accept(new RuntimeException("HTTP " + response.statusCode()));
                    return;
                }

                try (var lineStream = response.body()) {
                    lineStream
                            .filter(line -> line.startsWith("data: "))
                            .map(line -> line.substring(6).trim())
                            .takeWhile(data -> !"[DONE]".equals(data))
                            .forEach(dataJson -> {
                                String token = parseToken(dataJson);
                                if (token != null) {
                                    onToken.accept(token);
                                }
                            });
                }

                onComplete.run();

            } catch (Exception e) {
                onError.accept(e);
            }
        });
    }

    private String parseToken(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode delta = choices.get(0).path("delta");
                if (delta.has("content")) {
                    return delta.get("content").asText();
                }
            }
        } catch (Exception e) {
            // Ignore keep-alive or malformed lines
        }
        return null;
    }

    private String sendRequest(String payload) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

//            if (response.statusCode() != 200) {
//                throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
//            }

            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Failed to send request: " + e.getMessage(), e);
        }
    }

}
