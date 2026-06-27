package sn.uam.exam.examservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.examservice.domain.QuestionTestSamples.*;
import static sn.uam.exam.examservice.domain.QuizTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.uam.exam.examservice.web.rest.TestUtil;

class QuizTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Quiz.class);
        Quiz quiz1 = getQuizSample1();
        Quiz quiz2 = new Quiz();
        assertThat(quiz1).isNotEqualTo(quiz2);

        quiz2.setId(quiz1.getId());
        assertThat(quiz1).isEqualTo(quiz2);

        quiz2 = getQuizSample2();
        assertThat(quiz1).isNotEqualTo(quiz2);
    }

    @Test
    void questionsTest() {
        Quiz quiz = getQuizRandomSampleGenerator();
        Question questionBack = getQuestionRandomSampleGenerator();

        quiz.addQuestions(questionBack);
        assertThat(quiz.getQuestions()).containsOnly(questionBack);
        assertThat(questionBack.getQuiz()).isEqualTo(quiz);

        quiz.removeQuestions(questionBack);
        assertThat(quiz.getQuestions()).doesNotContain(questionBack);
        assertThat(questionBack.getQuiz()).isNull();

        quiz.questions(new HashSet<>(Set.of(questionBack)));
        assertThat(quiz.getQuestions()).containsOnly(questionBack);
        assertThat(questionBack.getQuiz()).isEqualTo(quiz);

        quiz.setQuestions(new HashSet<>());
        assertThat(quiz.getQuestions()).doesNotContain(questionBack);
        assertThat(questionBack.getQuiz()).isNull();
    }
}
