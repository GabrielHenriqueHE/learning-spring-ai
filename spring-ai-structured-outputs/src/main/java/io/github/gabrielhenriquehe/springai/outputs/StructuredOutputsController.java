package io.github.gabrielhenriquehe.springai.outputs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.ai.converter.StructuredOutputConverter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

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
