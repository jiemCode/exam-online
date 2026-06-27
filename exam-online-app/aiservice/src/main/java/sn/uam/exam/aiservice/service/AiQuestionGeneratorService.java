package sn.uam.exam.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

/**
 * Génère des questions via une API LLM OpenAI-compatible.
 * Configuration : {@code llm.api-key}, {@code llm.base-url}, {@code llm.model}.
 */
@Service
public class AiQuestionGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(AiQuestionGeneratorService.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String apiKey;
    private final String model;
    private final WebClient http;

    public AiQuestionGeneratorService(
        @Value("${llm.api-key:}") String apiKey,
        @Value("${llm.base-url:https://aiapiv2.pekpik.com/v1}") String baseUrl,
        @Value("${llm.model:gpt-5.5}") String model
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.http = WebClient.builder().baseUrl(baseUrl).build();
    }

    public GenerationResult generate(String topic, int count) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Clé LLM absente : définir la variable d'environnement OPENAI_API_KEY"
            );
        }

        String prompt = """
            Tu es un générateur de QCM pédagogiques. Génère %d questions sur la thématique : "%s".
            Réponds STRICTEMENT en JSON valide, sans markdown, sans commentaire, au format :
            {
              "questions": [
                {
                  "statement": "énoncé de la question",
                  "choices": ["choix A", "choix B", "choix C", "choix D"],
                  "correctIndex": 0
                }
              ]
            }
            """.formatted(count, topic);

        Map<String, Object> body = Map.of(
            "model", model,
            "messages", List.of(
                Map.of("role", "system", "content", "Tu génères des QCM en JSON strict."),
                Map.of("role", "user", "content", prompt)
            ),
            "temperature", 0.4
        );

        try {
            String resp = http
                .post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

            JsonNode root = MAPPER.readTree(resp);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            // Le LLM peut entourer le JSON de ```json … ``` - on nettoie.
            String cleaned = content.replaceAll("(?s)```(?:json)?", "").trim();
            JsonNode parsed = MAPPER.readTree(cleaned);

            List<GeneratedQuestionDTO> questions = new ArrayList<>();
            for (JsonNode q : parsed.path("questions")) {
                List<String> choices = new ArrayList<>();
                q.path("choices").forEach(c -> choices.add(c.asText()));
                questions.add(
                    new GeneratedQuestionDTO(
                        q.path("statement").asText(),
                        choices,
                        q.path("correctIndex").asInt(0)
                    )
                );
            }
            return new GenerationResult(topic, model, questions);
        } catch (Exception e) {
            log.error("Échec de l'appel LLM pour topic={}", topic, e);
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Échec de l'appel au LLM : " + e.getMessage(),
                e
            );
        }
    }

    // ----- DTOs -----
    public record GeneratedQuestionDTO(String statement, List<String> choices, int correctIndex) {}

    public record GenerationResult(String topic, String source, List<GeneratedQuestionDTO> questions) {}
}
