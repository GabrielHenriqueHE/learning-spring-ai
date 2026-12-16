package io.github.gabrielhenriquehe.springai.basics;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
