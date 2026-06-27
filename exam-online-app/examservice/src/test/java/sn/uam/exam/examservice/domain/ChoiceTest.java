package sn.uam.exam.examservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.examservice.domain.ChoiceTestSamples.*;
import static sn.uam.exam.examservice.domain.QuestionTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.uam.exam.examservice.web.rest.TestUtil;

class ChoiceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Choice.class);
        Choice choice1 = getChoiceSample1();
        Choice choice2 = new Choice();
        assertThat(choice1).isNotEqualTo(choice2);

        choice2.setId(choice1.getId());
        assertThat(choice1).isEqualTo(choice2);

        choice2 = getChoiceSample2();
        assertThat(choice1).isNotEqualTo(choice2);
    }

    @Test
    void questionTest() {
        Choice choice = getChoiceRandomSampleGenerator();
        Question questionBack = getQuestionRandomSampleGenerator();

        choice.setQuestion(questionBack);
        assertThat(choice.getQuestion()).isEqualTo(questionBack);

        choice.question(null);
        assertThat(choice.getQuestion()).isNull();
    }
}
