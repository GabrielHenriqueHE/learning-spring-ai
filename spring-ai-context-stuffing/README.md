# Spring AI Basics

## 004 - Context Stuffing

### Setting up AI model in `application.yaml` file.

```yaml
spring:
  application:
    name: spring-ai-prompt-stuffing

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

### Defining prompt and context

#### `resources/prompts/olympics-sports.st` prompt

```text
Use the following pieces of context to answer the question at the end. If you don't know the answer or if the context is not provided just say "I'm sorry but I don't know"

{context}

Question: {question}
```

#### `resources/context/olympics-sports.txt` context

```text
Archery, athletics, badminton, basketball , basketball 3×3, boxing, canoe slalom, canoe sprint, road cycling, cycling track, mountain biking, BMX freestyle, BMX racing, equestrian, fencing, football, golf, artistic gymnastics, rhythmic gymnastics, trampoline, handball, hockey, judo, modern pentathlon, rowing, rugby, sailing, shooting, table tennis, taekwondo, tennis, triathlon, volleyball, beach volleyball, diving, marathon swimming, artistic swimming, swimming, water polo, weightlifting,wrestling,breaking, sport climbing, skateboarding, and surf
```

### Configuring HTTP controller

```java
@RestController
@RequestMapping("/olympics")
public class OlympicsSportsController {

    @Value("classpath:/prompts/olympics-sports.st")
    private Resource template;

    @Value("classpath:/context/olympics-sports.txt")
    private Resource context;

    private final ChatClient client;

    public OlympicsSportsController(ChatClient.Builder builder) {
        this.client = builder.build();
    }

    @GetMapping("/sports")
    public Mono<String> getOlympicsSports(
        @RequestParam(value = "question", defaultValue = "What sports are included in the Summer Olympics?") String question,
        @RequestParam(value = "stuffIt", defaultValue = "false") boolean stuffIt
    ) {
        Prompt prompt = buildPrompt(question, stuffIt);

        return this.client.prompt(prompt)
            .stream()
            .content()
            .collectList()
            .map(chunk -> String.join("", chunk));
    }

    private Prompt buildPrompt(String question, boolean stuffIt) {
        PromptTemplate template = new PromptTemplate(this.template);

        Map<String, Object> map;

        if (stuffIt) {
            map = Map.of("question", question, "context", this.context);
        } else {
            map = Map.of("question", question, "context", "");
        }

        return template.create(map);
    }
}
```

### Calling API

> Note: `httpie` was used in this scenario to realize the HTTP requests.

#### Using Context Stuffing

```bash
http :8080/olympics/sports stuffIt==true
```

```text
The sports included in the list of activities are:

Archery, athletics, badminton, basketball, basketball 3x3, boxing, canoe slalom, canoe sprint, road cycling, cycling track, mountain biking, BMX freestyle, BMX racing, equestrian, fencing, football, golf, artistic gymnastics, rhythmic gymnastics, trampoline, handball, hockey, judo, modern pentathlon, rowing, rugby, sailing, shooting, table tennis, taekwondo, tennis, triathlon, volleyball, beach volleyball, diving, marathon swimming, artistic swimming, swimming, water polo, weightlifting, wrestling, breaking, sport climbing, skateboarding, and surf.
```

#### Without using context stuffing

```bash
http :8080/olympics/sports
```

```text
I'm sorry but I don't know
```
