package sn.uam.exam.examservice.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link sn.uam.exam.examservice.domain.Choice} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChoiceDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 500)
    private String label;

    @NotNull
    private Boolean correct;

    @NotNull
    private QuestionDTO question;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    public QuestionDTO getQuestion() {
        return question;
    }

    public void setQuestion(QuestionDTO question) {
        this.question = question;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChoiceDTO)) {
            return false;
        }

        ChoiceDTO choiceDTO = (ChoiceDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, choiceDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChoiceDTO{" +
            "id=" + getId() +
            ", label='" + getLabel() + "'" +
            ", correct='" + getCorrect() + "'" +
            ", question=" + getQuestion() +
            "}";
    }
}
