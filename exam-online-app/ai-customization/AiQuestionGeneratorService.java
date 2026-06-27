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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Génère des questions via une API LLM OpenAI-compatible.
 */
@Service
public class AiQuestionGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(AiQuestionGeneratorService.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final WebClient http;

    public AiQuestionGeneratorService(
        @Value("${llm.api-key:}") String apiKey,
        @Value("${llm.base-url:https://aiapiv2.pekpik.com/v1}") String baseUrl,
        @Value("${llm.model:gpt-5.5}") String model
    ) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.http = WebClient.builder().baseUrl(baseUrl).build();
    }

    public GenerationResult generate(String topic, int count) {
        if (apiKey == null || apiKey.isBlank()) {
            log.info("LLM api-key absente, mode stub pour topic={}", topic);
            return new GenerationResult(topic, "stub", stub(topic, count));
        }
        try {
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

            String resp = http.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

            JsonNode root = MAPPER.readTree(resp);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            String cleaned = content.replaceAll("(?s)```(?:json)?", "").trim();
            JsonNode parsed = MAPPER.readTree(cleaned);
            List<GeneratedQuestionDTO> questions = new ArrayList<>();
            for (JsonNode q : parsed.path("questions")) {
                List<String> choices = new ArrayList<>();
                q.path("choices").forEach(c -> choices.add(c.asText()));
                questions.add(new GeneratedQuestionDTO(q.path("statement").asText(), choices, q.path("correctIndex").asInt(0)));
            }
            return new GenerationResult(topic, model, questions);
        } catch (Exception e) {
            log.warn("Échec appel LLM, fallback stub", e);
            return new GenerationResult(topic, "stub-fallback", stub(topic, count));
        }
    }

    private List<GeneratedQuestionDTO> stub(String topic, int count) {
        List<GeneratedQuestionDTO> base = List.of(
            new GeneratedQuestionDTO(
                "Question d'exemple sur \"" + topic + "\" - propriété fondamentale ?",
                List.of("Réponse A", "Réponse B (correcte)", "Réponse C", "Réponse D"),
                1
            ),
            new GeneratedQuestionDTO(
                "Deuxième question sur \"" + topic + "\" - citez un cas d'usage.",
                List.of("Cas 1 (correct)", "Cas 2", "Cas 3", "Cas 4"),
                0
            ),
            new GeneratedQuestionDTO(
                "Troisième question sur \"" + topic + "\" - quel est l'avantage principal ?",
                List.of("Coût", "Performance (correct)", "Facilité", "Esthétique"),
                1
            )
        );
        return base.subList(0, Math.min(count, base.size()));
    }

    // ----- DTOs -----
    public record GeneratedQuestionDTO(String statement, List<String> choices, int correctIndex) {}
    public record GenerationResult(String topic, String source, List<GeneratedQuestionDTO> questions) {}
}
