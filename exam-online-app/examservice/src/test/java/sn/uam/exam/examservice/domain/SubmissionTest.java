package sn.uam.exam.examservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.examservice.domain.AnswerTestSamples.*;
import static sn.uam.exam.examservice.domain.QuizTestSamples.*;
import static sn.uam.exam.examservice.domain.SubmissionTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.uam.exam.examservice.web.rest.TestUtil;

class SubmissionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Submission.class);
        Submission submission1 = getSubmissionSample1();
        Submission submission2 = new Submission();
        assertThat(submission1).isNotEqualTo(submission2);

        submission2.setId(submission1.getId());
        assertThat(submission1).isEqualTo(submission2);

        submission2 = getSubmissionSample2();
        assertThat(submission1).isNotEqualTo(submission2);
    }

    @Test
    void answersTest() {
        Submission submission = getSubmissionRandomSampleGenerator();
        Answer answerBack = getAnswerRandomSampleGenerator();

        submission.addAnswers(answerBack);
        assertThat(submission.getAnswers()).containsOnly(answerBack);
        assertThat(answerBack.getSubmission()).isEqualTo(submission);

        submission.removeAnswers(answerBack);
        assertThat(submission.getAnswers()).doesNotContain(answerBack);
        assertThat(answerBack.getSubmission()).isNull();

        submission.answers(new HashSet<>(Set.of(answerBack)));
        assertThat(submission.getAnswers()).containsOnly(answerBack);
        assertThat(answerBack.getSubmission()).isEqualTo(submission);

        submission.setAnswers(new HashSet<>());
        assertThat(submission.getAnswers()).doesNotContain(answerBack);
        assertThat(answerBack.getSubmission()).isNull();
    }

    @Test
    void quizTest() {
        Submission submission = getSubmissionRandomSampleGenerator();
        Quiz quizBack = getQuizRandomSampleGenerator();

        submission.setQuiz(quizBack);
        assertThat(submission.getQuiz()).isEqualTo(quizBack);

        submission.quiz(null);
        assertThat(submission.getQuiz()).isNull();
    }
}
