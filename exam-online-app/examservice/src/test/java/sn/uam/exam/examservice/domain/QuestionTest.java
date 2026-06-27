package sn.uam.exam.examservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.examservice.domain.ChoiceTestSamples.*;
import static sn.uam.exam.examservice.domain.QuestionTestSamples.*;
import static sn.uam.exam.examservice.domain.QuizTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.uam.exam.examservice.web.rest.TestUtil;

class QuestionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Question.class);
        Question question1 = getQuestionSample1();
        Question question2 = new Question();
        assertThat(question1).isNotEqualTo(question2);

        question2.setId(question1.getId());
        assertThat(question1).isEqualTo(question2);

        question2 = getQuestionSample2();
        assertThat(question1).isNotEqualTo(question2);
    }

    @Test
    void choicesTest() {
        Question question = getQuestionRandomSampleGenerator();
        Choice choiceBack = getChoiceRandomSampleGenerator();

        question.addChoices(choiceBack);
        assertThat(question.getChoices()).containsOnly(choiceBack);
        assertThat(choiceBack.getQuestion()).isEqualTo(question);

        question.removeChoices(choiceBack);
        assertThat(question.getChoices()).doesNotContain(choiceBack);
        assertThat(choiceBack.getQuestion()).isNull();

        question.choices(new HashSet<>(Set.of(choiceBack)));
        assertThat(question.getChoices()).containsOnly(choiceBack);
        assertThat(choiceBack.getQuestion()).isEqualTo(question);

        question.setChoices(new HashSet<>());
        assertThat(question.getChoices()).doesNotContain(choiceBack);
        assertThat(choiceBack.getQuestion()).isNull();
    }

    @Test
    void quizTest() {
        Question question = getQuestionRandomSampleGenerator();
        Quiz quizBack = getQuizRandomSampleGenerator();

        question.setQuiz(quizBack);
        assertThat(question.getQuiz()).isEqualTo(quizBack);

        question.quiz(null);
        assertThat(question.getQuiz()).isNull();
    }
}
