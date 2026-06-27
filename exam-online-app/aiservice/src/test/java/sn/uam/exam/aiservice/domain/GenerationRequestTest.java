package sn.uam.exam.aiservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.aiservice.domain.GeneratedQuestionTestSamples.*;
import static sn.uam.exam.aiservice.domain.GenerationRequestTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.uam.exam.aiservice.web.rest.TestUtil;

class GenerationRequestTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GenerationRequest.class);
        GenerationRequest generationRequest1 = getGenerationRequestSample1();
        GenerationRequest generationRequest2 = new GenerationRequest();
        assertThat(generationRequest1).isNotEqualTo(generationRequest2);

        generationRequest2.setId(generationRequest1.getId());
        assertThat(generationRequest1).isEqualTo(generationRequest2);

        generationRequest2 = getGenerationRequestSample2();
        assertThat(generationRequest1).isNotEqualTo(generationRequest2);
    }

    @Test
    void questionsTest() {
        GenerationRequest generationRequest = getGenerationRequestRandomSampleGenerator();
        GeneratedQuestion generatedQuestionBack = getGeneratedQuestionRandomSampleGenerator();

        generationRequest.addQuestions(generatedQuestionBack);
        assertThat(generationRequest.getQuestions()).containsOnly(generatedQuestionBack);
        assertThat(generatedQuestionBack.getRequest()).isEqualTo(generationRequest);

        generationRequest.removeQuestions(generatedQuestionBack);
        assertThat(generationRequest.getQuestions()).doesNotContain(generatedQuestionBack);
        assertThat(generatedQuestionBack.getRequest()).isNull();

        generationRequest.questions(new HashSet<>(Set.of(generatedQuestionBack)));
        assertThat(generationRequest.getQuestions()).containsOnly(generatedQuestionBack);
        assertThat(generatedQuestionBack.getRequest()).isEqualTo(generationRequest);

        generationRequest.setQuestions(new HashSet<>());
        assertThat(generationRequest.getQuestions()).doesNotContain(generatedQuestionBack);
        assertThat(generatedQuestionBack.getRequest()).isNull();
    }
}
