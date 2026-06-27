package sn.uam.exam.aiservice.web.rest;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sn.uam.exam.aiservice.service.AiQuestionGeneratorService;
import sn.uam.exam.aiservice.service.AiQuestionGeneratorService.GenerationResult;

/**
 * Endpoint : POST /api/ai/generate?topic=...&count=3
 *
 * Le gateway l'expose à /services/aiservice/api/ai/generate via Eureka.
 */
@RestController
@RequestMapping("/api/ai")
public class AiResource {

    private final AiQuestionGeneratorService service;

    public AiResource(AiQuestionGeneratorService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public GenerationResult generate(
        @RequestParam @NotBlank String topic,
        @RequestParam(defaultValue = "3") @Min(1) @Max(10) int count
    ) {
        return service.generate(topic, count);
    }
}
