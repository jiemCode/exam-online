package sn.uam.exam.aiservice.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import sn.uam.exam.aiservice.domain.enumeration.Difficulty;
import sn.uam.exam.aiservice.domain.enumeration.RequestStatus;

/**
 * A DTO for the {@link sn.uam.exam.aiservice.domain.GenerationRequest} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GenerationRequestDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String topic;

    @NotNull
    @Min(value = 1)
    @Max(value = 20)
    private Integer numberOfQuestions;

    private Difficulty difficulty;

    private String requestedBy;

    private Instant requestedAt;

    private RequestStatus status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public void setNumberOfQuestions(Integer numberOfQuestions) {
        this.numberOfQuestions = numberOfQuestions;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(Instant requestedAt) {
        this.requestedAt = requestedAt;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GenerationRequestDTO)) {
            return false;
        }

        GenerationRequestDTO generationRequestDTO = (GenerationRequestDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, generationRequestDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GenerationRequestDTO{" +
            "id=" + getId() +
            ", topic='" + getTopic() + "'" +
            ", numberOfQuestions=" + getNumberOfQuestions() +
            ", difficulty='" + getDifficulty() + "'" +
            ", requestedBy='" + getRequestedBy() + "'" +
            ", requestedAt='" + getRequestedAt() + "'" +
            ", status='" + getStatus() + "'" +
            "}";
    }
}
