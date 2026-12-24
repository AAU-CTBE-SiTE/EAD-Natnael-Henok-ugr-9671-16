package com.craft.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * A service backed by a ChatClient.
 *
 * Constructor injection: Spring sees the ChatClient.Builder parameter and passes in the
 * builder that the Spring AI auto-configuration created. We never write "new" for it.
 */
@Service
public class AiChatService {

    private final ChatClient chatClient;

    public AiChatService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a friendly teaching assistant for university software "
                        + "engineering students. Answer clearly and briefly.")
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()   // start building a request
                .user(question)      // the user's message
                .call()              // send it to the model and wait for the full answer
                .content();          // just the text of the answer
    }
}
