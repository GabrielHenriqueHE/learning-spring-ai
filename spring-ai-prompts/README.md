# Spring AI Basics

## 002 - Using Spring AI Prompts

### Exposing routes that call AI models

#### Setting up AI model in `application.yaml` file.

In this case, `gemma4:e2b` model was used locally with `ollama`. You can find it
at [gemma4](https://ollama.com/library/gemma4).

```yaml
spring:
  application:
    name: spring-ai-prompts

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
@RequestMapping("/dad-jokes")
public class DadJokesController {

    private final ChatClient client;

    public DadJokesController(ChatClient.Builder builder) {
        this.client = builder.build();
    }

    @GetMapping("/{theme}")
    public Mono<String> dadJokes(@PathVariable(name = "theme") String theme) {
        return this.client.prompt(buildPrompt(theme))
            .stream()
            .content()
            .collectList()
            .map(chunks -> String.join("", chunks));
    }

    @GetMapping("/{theme}/stream")
    public Flux<String> streamingDadJokes(@PathVariable(name = "theme") String theme) {
        return this.client.prompt(buildPrompt(theme)).stream().content();
    }

    private static Prompt buildPrompt(String theme) {
        return PromptTemplate.builder()
            .template("Tell me a dad joke about {theme}.")
            .variables(Map.of(
                "theme", theme
            ))
            .build()
            .create();
    }
}
```

> Note: `httpie` was used in this scenario to realize the HTTP requests.

```bash
http :8080/dad-jokes/cats
```

```bash
http :8080/dad-jokes/cats/stream
```