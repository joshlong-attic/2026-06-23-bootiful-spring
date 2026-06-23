package com.example.more_bootiful;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@SpringBootApplication
public class MoreBootifulApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoreBootifulApplication.class, args);
    }

}

record Dog(@Id int id, String name, String description) {
}

interface DogRepository extends ListCrudRepository<Dog, Integer> {
}

@Configuration
class AiConfiguration {

    @Bean
    QuestionAnswerAdvisor questionAnswerAdvisor(VectorStore vectorStore) {
        return QuestionAnswerAdvisor
                .builder(vectorStore)
                .build();
    }
}

@Controller
@ResponseBody
class AssistantController {

    private final ChatClient ai;

    AssistantController(
            QuestionAnswerAdvisor questionAnswerAdvisor,
            DogRepository repository,
            VectorStore vectorStore,
            ChatClient.Builder ai) {

        if (false)
            repository.findAll().forEach(dog -> {
                var document = new Document("id: %s, name: %s, description: %s".formatted(dog.id(),
                        dog.name(), dog.description()));
                vectorStore.add(List.of(document));
            });

        this.ai = ai
                .defaultAdvisors(questionAnswerAdvisor)
                .build();
    }

    @GetMapping("/ask")
    String ask(@RequestParam String question) {
        return this.ai
                .prompt()
                .user(question)
                .call()
                .content();
    }
}