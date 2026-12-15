# Spring AI Basics

## 001 - Getting started with Spring AI

### Exposing routes that call AI models

#### Setting up AI model in `application.yaml` file.

In this case, `gemma4:e2b` model was used locally with `ollama`. You can find it
at [gemma4](https://ollama.com/library/gemma4).

```yaml
spring:
  application:
    name: spring-ai-basics

  ai:
    model:
      chat: ollama

    ollama:
      base-url: http://localhost:11434

      chat:
        format: json # Change if wanted to generate structured outputs
        model: gemma4:e2b

      init:
        pull-model-strategy: never
```

#### Configuring HTTP controller

```java
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatModel model;

    public ChatController(ChatModel model) {
        this.model = model;
    }

    @PostMapping("/completion")
    public Mono<String> completion(@RequestBody ChatCompletionRequest request) {
        return this.model
            .stream(request.prompt())
            .collectList()
            .map(chunks -> String.join("", chunks));
    }

    @PostMapping("/completion/stream")
    public Flux<String> streamingCompletion(@RequestBody ChatCompletionRequest request) {
        return this.model.stream(request.prompt());
    }

    public record ChatCompletionRequest(String prompt) {
    }
}
```

#### Calling endpoints

> Note: `httpie` was used in this scenario to realize the HTTP requests.

```bash
http POST :8080/chat/completion --raw='{"prompt": "Tell me a joke."}' -j
```

```bash
http POST :8080/chat/completion/stream --raw='{"prompt": "Tell me a joke."}' -j
```