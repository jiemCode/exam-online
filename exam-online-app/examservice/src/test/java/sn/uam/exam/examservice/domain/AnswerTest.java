package sn.uam.exam.examservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.uam.exam.examservice.domain.AnswerTestSamples.*;
import static sn.uam.exam.examservice.domain.SubmissionTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.uam.exam.examservice.web.rest.TestUtil;

class AnswerTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Answer.class);
        Answer answer1 = getAnswerSample1();
        Answer answer2 = new Answer();
        assertThat(answer1).isNotEqualTo(answer2);

        answer2.setId(answer1.getId());
        assertThat(answer1).isEqualTo(answer2);

        answer2 = getAnswerSample2();
        assertThat(answer1).isNotEqualTo(answer2);
    }

    @Test
    void submissionTest() {
        Answer answer = getAnswerRandomSampleGenerator();
        Submission submissionBack = getSubmissionRandomSampleGenerator();

        answer.setSubmission(submissionBack);
        assertThat(answer.getSubmission()).isEqualTo(submissionBack);

        answer.submission(null);
        assertThat(answer.getSubmission()).isNull();
    }
}
