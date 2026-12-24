# Spring AI Lab: Ollama + ChatClient

A Spring Boot app that talks to a local LLM through Spring AI and Ollama.

## Task 1: Run an Ollama model independently of Spring
```
brew install ollama
brew services start ollama          # starts the server on http://localhost:11434
ollama pull llama3.2                # download the model (about 2 GB)
ollama run llama3.2                 # chat in the terminal, type /bye to leave
ollama list                         # shows the downloaded models
curl http://localhost:11434/api/generate -d '{"model":"llama3.2","prompt":"Why is the sky blue?","stream":false}'
```
The last command talks to Ollama's own HTTP API. The Spring app does the same thing for us.

## Task 2: The project
Spring Boot 3.4.5, Java 21, `spring-boot-starter-web` and `spring-ai-starter-model-ollama`
(versions kept in line by the `spring-ai-bom`, Spring AI 1.0.0).
Settings are in `src/main/resources/application.properties`.

## Task 3: Concepts

**ChatModel** (`org.springframework.ai.chat.model.ChatModel`) is the core Spring AI interface for
talking to a language model. It takes a `Prompt` and returns a `ChatResponse` (or just a `String`
with `call(String)`). It is a portable abstraction: OpenAI, Anthropic, Ollama and others each
provide an implementation, so your code does not depend on one vendor.

**OllamaChatModel** (`org.springframework.ai.ollama.OllamaChatModel`) is the implementation of
`ChatModel` for Ollama. It turns a Prompt into an HTTP request to the Ollama server (`/api/chat`),
using the model and options from `spring.ai.ollama.*`, and turns the reply into a `ChatResponse`.

**ChatClient** (`org.springframework.ai.chat.client.ChatClient`) is a higher-level fluent API built
on top of a `ChatModel`: `chatClient.prompt().user("...").call().content()`. It adds default system
prompts, streaming, mapping answers to Java objects and advisors (memory, RAG). You create one
from a `ChatClient.Builder`. Use `ChatModel` for simple direct calls and `ChatClient` for
application code.

**Spring Boot auto-configuration** is how the beans appear without us declaring them. The starter
jar lists configuration classes (such as `OllamaAutoConfiguration` and `ChatClientAutoConfiguration`)
in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. Boot loads
them at startup and conditions such as `@ConditionalOnClass` and `@ConditionalOnProperty` decide
whether each one applies. The result: an `OllamaApi`, an `OllamaChatModel` (as a `ChatModel`) and
a `ChatClient.Builder`, configured from `application.properties`. Run with `--debug` to see the
conditions report. Call `GET /api/ai/info` to see which class was created.

## Task 4: Constructor injection
`AiChatService` receives the auto-configured `ChatClient.Builder` through its constructor, builds a
`ChatClient` with a default system prompt, and offers `ask(String)`. `AiController` receives the
service, the `ChatModel` and the model name through its constructor.

## Task 5: REST endpoints (port 8080)
| Method | URL | Uses |
|---|---|---|
| GET | `/api/ai/chat?message=...` | ChatClient service |
| POST | `/api/ai/chat` with `{"message":"..."}` | ChatClient service, JSON in and out |
| GET | `/api/ai/chat-model?message=...` | ChatModel directly |
| GET | `/api/ai/info` | shows the auto-configured bean class |

```
curl "http://localhost:8080/api/ai/chat?message=Why%20is%20the%20sky%20blue"
curl -X POST http://localhost:8080/api/ai/chat -H "Content-Type: application/json" -d '{"message":"Explain dependency injection in two sentences."}'
curl http://localhost:8080/api/ai/info
```
The first request is slow because Ollama loads the model into memory.

## Troubleshooting
- `Connection refused`: Ollama is not running. Start it with `brew services start ollama`.
- `model "llama3.2" not found`: run `ollama pull llama3.2`, or change the model in `application.properties`.
