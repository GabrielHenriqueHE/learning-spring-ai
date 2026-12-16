package io.github.gabrielhenriquehe.springai.prompts;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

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
