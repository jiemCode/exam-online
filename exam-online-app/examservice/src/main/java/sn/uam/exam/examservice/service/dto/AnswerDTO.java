package sn.uam.exam.examservice.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link sn.uam.exam.examservice.domain.Answer} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AnswerDTO implements Serializable {

    private Long id;

    @NotNull
    private Long questionId;

    @Size(max = 2000)
    private String freeText;

    private String selectedChoiceIds;

    @NotNull
    private SubmissionDTO submission;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getFreeText() {
        return freeText;
    }

    public void setFreeText(String freeText) {
        this.freeText = freeText;
    }

    public String getSelectedChoiceIds() {
        return selectedChoiceIds;
    }

    public void setSelectedChoiceIds(String selectedChoiceIds) {
        this.selectedChoiceIds = selectedChoiceIds;
    }

    public SubmissionDTO getSubmission() {
        return submission;
    }

    public void setSubmission(SubmissionDTO submission) {
        this.submission = submission;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AnswerDTO)) {
            return false;
        }

        AnswerDTO answerDTO = (AnswerDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, answerDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AnswerDTO{" +
            "id=" + getId() +
            ", questionId=" + getQuestionId() +
            ", freeText='" + getFreeText() + "'" +
            ", selectedChoiceIds='" + getSelectedChoiceIds() + "'" +
            ", submission=" + getSubmission() +
            "}";
    }
}
