package io.github.gabrielhenriquehe.springai.context.stuffing;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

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
