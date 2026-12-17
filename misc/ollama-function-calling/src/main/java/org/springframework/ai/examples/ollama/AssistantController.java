package org.springframework.ai.examples.ollama;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final ChatClient chatClient;

    public AssistantController(ChatClient.Builder builder, WeatherTools weatherTools) {
        this.chatClient = builder
                .defaultSystem("""
                            You are a weather assistant.
                            Always use the getWeather tool for weather-related queries.
                            Answer using only the information returned by the tool.
                            Do not invent weather information.
                            """)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultTools(weatherTools)
                .build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {
        return this.chatClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    public record ChatRequest(String message) {}
}
