package sn.uam.exam.aiservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.aiservice.domain.GeneratedQuestionTestSamples.*;
import static sn.uam.exam.aiservice.domain.GenerationRequestTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.uam.exam.aiservice.web.rest.TestUtil;

class GeneratedQuestionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GeneratedQuestion.class);
        GeneratedQuestion generatedQuestion1 = getGeneratedQuestionSample1();
        GeneratedQuestion generatedQuestion2 = new GeneratedQuestion();
        assertThat(generatedQuestion1).isNotEqualTo(generatedQuestion2);

        generatedQuestion2.setId(generatedQuestion1.getId());
        assertThat(generatedQuestion1).isEqualTo(generatedQuestion2);

        generatedQuestion2 = getGeneratedQuestionSample2();
        assertThat(generatedQuestion1).isNotEqualTo(generatedQuestion2);
    }

    @Test
    void requestTest() {
        GeneratedQuestion generatedQuestion = getGeneratedQuestionRandomSampleGenerator();
        GenerationRequest generationRequestBack = getGenerationRequestRandomSampleGenerator();

        generatedQuestion.setRequest(generationRequestBack);
        assertThat(generatedQuestion.getRequest()).isEqualTo(generationRequestBack);

        generatedQuestion.request(null);
        assertThat(generatedQuestion.getRequest()).isNull();
    }
}
