package com.rakesh.SpringAI;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Structured Output Converters

@RestController
public class MovieController {

    private ChatClient chatClient;

    public MovieController(OpenAiChatModel openAiChatModel)
    {
        this.chatClient = ChatClient.create(openAiChatModel);
    }

    @GetMapping("/movies")
    public List<String> getMovies(@RequestParam String name)
    {
        String message = """
                 List top 5 movies of {name}
                 {format}
                """;

        ListOutputConverter outputConverter = new ListOutputConverter();

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", outputConverter.getFormat()));

        List<String> movies = outputConverter.convert(Objects.requireNonNull(chatClient.prompt(prompt).call().content()));
        return movies;
    }

    @GetMapping("/movie")
    public Movie getMovieData(@RequestParam String name)
    {
        String message = """
                 Get me the best movie of {name}
                 {format}
                """;

        BeanOutputConverter<Movie> converter = new BeanOutputConverter<>(Movie.class);

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", converter.getFormat()));

        return converter.convert(Objects.requireNonNull(chatClient.prompt(prompt).call().content()));
    }

    @GetMapping("/movieList")
    public List<Movie> getMovieList(@RequestParam String name)
    {
        String message = """
                 Get me the top 6 best movie of {name}
                 {format}
                """;

        BeanOutputConverter<List<Movie>> converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<Movie>>() {});

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", converter.getFormat()));

        return converter.convert(Objects.requireNonNull(chatClient.prompt(prompt).call().content()));
    }
}
