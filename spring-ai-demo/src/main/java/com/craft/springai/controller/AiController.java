package com.craft.springai.controller;

import com.craft.springai.dto.ChatReply;
import com.craft.springai.dto.ChatRequest;
import com.craft.springai.service.AiChatService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiChatService aiChatService;
    private final ChatModel chatModel;
    private final String modelName;

    // Constructor injection of all three dependencies
    public AiController(AiChatService aiChatService,
                        ChatModel chatModel,
                        @Value("${spring.ai.ollama.chat.options.model}") String modelName) {
        this.aiChatService = aiChatService;
        this.chatModel = chatModel;
        this.modelName = modelName;
    }

    // ChatClient path:  GET /api/ai/chat?message=...
    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message) {
        return aiChatService.ask(message);
    }

    // ChatClient path with JSON:  POST /api/ai/chat   { "message": "..." }
    @PostMapping("/chat")
    public ChatReply chatJson(@RequestBody ChatRequest request) {
        String answer = aiChatService.ask(request.message());
        return new ChatReply(request.message(), answer);
    }

    // ChatModel path (lower level, no ChatClient):  GET /api/ai/chat-model?message=...
    @GetMapping("/chat-model")
    public String chatWithModel(@RequestParam("message") String message) {
        return chatModel.call(message);
    }

    // Shows what the auto-configuration created:  GET /api/ai/info
    @GetMapping("/info")
    public Map<String, String> info() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("chatModelBeanClass", chatModel.getClass().getName());
        info.put("configuredModel", modelName);
        return info;
    }
}
