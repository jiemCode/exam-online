package sn.uam.exam.aiservice.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link sn.uam.exam.aiservice.domain.GeneratedQuestion} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GeneratedQuestionDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 1000)
    private String statement;

    @Size(max = 2000)
    private String proposedChoices;

    @Size(max = 500)
    private String correctAnswer;

    @NotNull
    private GenerationRequestDTO request;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatement() {
        return statement;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public String getProposedChoices() {
        return proposedChoices;
    }

    public void setProposedChoices(String proposedChoices) {
        this.proposedChoices = proposedChoices;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public GenerationRequestDTO getRequest() {
        return request;
    }

    public void setRequest(GenerationRequestDTO request) {
        this.request = request;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GeneratedQuestionDTO)) {
            return false;
        }

        GeneratedQuestionDTO generatedQuestionDTO = (GeneratedQuestionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, generatedQuestionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GeneratedQuestionDTO{" +
            "id=" + getId() +
            ", statement='" + getStatement() + "'" +
            ", proposedChoices='" + getProposedChoices() + "'" +
            ", correctAnswer='" + getCorrectAnswer() + "'" +
            ", request=" + getRequest() +
            "}";
    }
}
