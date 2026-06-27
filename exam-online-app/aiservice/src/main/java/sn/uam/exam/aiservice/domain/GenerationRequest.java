package sn.uam.exam.aiservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import sn.uam.exam.aiservice.domain.enumeration.Difficulty;
import sn.uam.exam.aiservice.domain.enumeration.RequestStatus;

/**
 * A GenerationRequest.
 */
@Entity
@Table(name = "generation_request")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GenerationRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "topic", length = 200, nullable = false)
    private String topic;

    @NotNull
    @Min(value = 1)
    @Max(value = 20)
    @Column(name = "number_of_questions", nullable = false)
    private Integer numberOfQuestions;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty")
    private Difficulty difficulty;

    @Column(name = "requested_by")
    private String requestedBy;

    @Column(name = "requested_at")
    private Instant requestedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestStatus status;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "request")
    @JsonIgnoreProperties(value = { "request" }, allowSetters = true)
    private Set<GeneratedQuestion> questions = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GenerationRequest id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTopic() {
        return this.topic;
    }

    public GenerationRequest topic(String topic) {
        this.setTopic(topic);
        return this;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getNumberOfQuestions() {
        return this.numberOfQuestions;
    }

    public GenerationRequest numberOfQuestions(Integer numberOfQuestions) {
        this.setNumberOfQuestions(numberOfQuestions);
        return this;
    }

    public void setNumberOfQuestions(Integer numberOfQuestions) {
        this.numberOfQuestions = numberOfQuestions;
    }

    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    public GenerationRequest difficulty(Difficulty difficulty) {
        this.setDifficulty(difficulty);
        return this;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getRequestedBy() {
        return this.requestedBy;
    }

    public GenerationRequest requestedBy(String requestedBy) {
        this.setRequestedBy(requestedBy);
        return this;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public Instant getRequestedAt() {
        return this.requestedAt;
    }

    public GenerationRequest requestedAt(Instant requestedAt) {
        this.setRequestedAt(requestedAt);
        return this;
    }

    public void setRequestedAt(Instant requestedAt) {
        this.requestedAt = requestedAt;
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public GenerationRequest status(RequestStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Set<GeneratedQuestion> getQuestions() {
        return this.questions;
    }

    public void setQuestions(Set<GeneratedQuestion> generatedQuestions) {
        if (this.questions != null) {
            this.questions.forEach(i -> i.setRequest(null));
        }
        if (generatedQuestions != null) {
            generatedQuestions.forEach(i -> i.setRequest(this));
        }
        this.questions = generatedQuestions;
    }

    public GenerationRequest questions(Set<GeneratedQuestion> generatedQuestions) {
        this.setQuestions(generatedQuestions);
        return this;
    }

    public GenerationRequest addQuestions(GeneratedQuestion generatedQuestion) {
        this.questions.add(generatedQuestion);
        generatedQuestion.setRequest(this);
        return this;
    }

    public GenerationRequest removeQuestions(GeneratedQuestion generatedQuestion) {
        this.questions.remove(generatedQuestion);
        generatedQuestion.setRequest(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GenerationRequest)) {
            return false;
        }
        return getId() != null && getId().equals(((GenerationRequest) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GenerationRequest{" +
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
