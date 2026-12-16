# Spring AI Basics

## 003 - Structured outputs

### Setting up AI model in `application.yaml` file

In this case, `gemma4:e2b` model was used locally with `ollama`. You can find it
at [gemma4](https://ollama.com/library/gemma4).

```yaml
spring:
  application:
    name: spring-ai-structured-outputs

  ai:
    model:
      chat: ollama

    ollama:
      base-url: http://localhost:11434

      chat:
        model: gemma4:e2b

      init:
        pull-model-strategy: never
```

> `spring.ai.chat.format` property might not be defined in this scenario.

### Defining structured output schema

```java
public record SongsOutput(String singer, List<String> songs) {
}
```

### Configuring HTTP controller

```java
@RestController
@RequestMapping("/outputs")
public class StructuredOutputsController {

    private final ChatClient client;

    public StructuredOutputsController(ChatClient.Builder builder) {
        this.client = builder.build();
    }

    @GetMapping("/raw-string")
    public Flux<String> rawString() {
        return this.client.prompt(prompt())
            .stream()
            .content();
    }

    @GetMapping("/list")
    public Mono<List<String>> list() {
        ListOutputConverter converter = new ListOutputConverter();

        return this.client.prompt(prompt(converter))
            .stream()
            .content()
            .collectList()
            .map(chunks -> String.join("", chunks))
            .map(converter::convert);
    }

    @GetMapping("/map")
    public Mono<Map<String, Object>> map() {
        MapOutputConverter converter = new MapOutputConverter();

        return this.client.prompt(prompt(converter))
            .stream()
            .content()
            .collectList()
            .map(chunks -> String.join("", chunks))
            .map(converter::convert);
    }

    @GetMapping("/custom-bean")
    public Mono<?> customBean() {
        BeanOutputConverter<SongsOutput> converter = new BeanOutputConverter<>(SongsOutput.class);

        return this.client.prompt(prompt(converter))
            .stream()
            .content()
            .collectList()
            .map(chunks -> String.join("", chunks))
            .map(converter::convert);
    }

    private static Prompt prompt(StructuredOutputConverter<?> converter) {
        return PromptTemplate.builder()
            .template("""
                Give me a list of top 10 songs of Lana Del Rey. If you don't know, just say 'I don't know'. {format}
                """)
            .variables(Map.of("format", converter.getFormat()))
            .build()
            .create();
    }

    private static Prompt prompt() {
        return Prompt.builder()
            .messages(new UserMessage("Give me a list of top 10 songs of Lana Del Rey. If you don't know, just say 'I don't know'."))
            .build();
    }

    public record SongsOutput(String singer, List<String> songs) {
    }
}
```

### Making HTTP requests

#### Raw text format

```bash
http :8080/outputs/raw-string
```

```text
HTTP/1.1 200 OK
Content-Type: text/plain;charset=UTF-8
transfer-encoding: chunked

Here is a list of 10 of Lana Del Rey's most popular and iconic songs, often cited as her biggest hits:

1. **Summertime Sadness**
2. **Young and Beautiful**
3. **National Anthem**
4. **Blue Jeans**
5. **Venice Bitch**
6. **Carta di Rose**
7. **Good Days**
8. **White Dress**
9. **Norman fucking Rockwell**
10. **Feeling Good**
```

#### List output format

```bash
http :8080/outputs/list
```

```text
➜  ~ http :8080/outputs/list      
HTTP/1.1 200 OK
Content-Length: 173
Content-Type: application/json

[
    "Summertime Sadness",
    "Blue Jeans",
    "National Anthem",
    "Young and Beautiful",
    "Lover",
    "Road to Nowhere",
    "Born to Die",
    "Video Games",
    "Sweet Child o' Mine",
    "Hollywood Heartache"
]

```

#### Map output format

```bash
http :8080/outputs/map
```

```text
➜  ~ http :8080/outputs/map 
HTTP/1.1 200 OK
Content-Length: 188
Content-Type: application/json

{
    "Blue Jeans": "",
    "Born to Die": "",
    "Feeling Good": "",
    "Lover": "",
    "National Anthem": "",
    "Road to Nowhere": "",
    "Summertime Sadness": "",
    "Venice Bitch": "",
    "West Coast": "",
    "Young and Beautiful": ""
}

```

#### Custom bean output format

```bash
http :8080/outputs/custom-bean
```

```text
➜  ~ http :8080/outputs/custom-bean
HTTP/1.1 200 OK
Content-Length: 201
Content-Type: application/json

{
    "singer": "Lana Del Rey",
    "songs": [
        "Summertime Sadness",
        "Blue Jeans",
        "National Anthem",
        "Young and Beautiful",
        "Lover",
        "Video Games",
        "Sweet Child O' Mine",
        "Norman F***ing Rockwell",
        "Paris",
        "Born to Die"
    ]
}

```