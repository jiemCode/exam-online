package sn.uam.exam.aiservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;

/**
 * A GeneratedQuestion.
 */
@Entity
@Table(name = "generated_question")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GeneratedQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 1000)
    @Column(name = "statement", length = 1000, nullable = false)
    private String statement;

    @Size(max = 2000)
    @Column(name = "proposed_choices", length = 2000)
    private String proposedChoices;

    @Size(max = 500)
    @Column(name = "correct_answer", length = 500)
    private String correctAnswer;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "questions" }, allowSetters = true)
    private GenerationRequest request;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GeneratedQuestion id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatement() {
        return this.statement;
    }

    public GeneratedQuestion statement(String statement) {
        this.setStatement(statement);
        return this;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public String getProposedChoices() {
        return this.proposedChoices;
    }

    public GeneratedQuestion proposedChoices(String proposedChoices) {
        this.setProposedChoices(proposedChoices);
        return this;
    }

    public void setProposedChoices(String proposedChoices) {
        this.proposedChoices = proposedChoices;
    }

    public String getCorrectAnswer() {
        return this.correctAnswer;
    }

    public GeneratedQuestion correctAnswer(String correctAnswer) {
        this.setCorrectAnswer(correctAnswer);
        return this;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public GenerationRequest getRequest() {
        return this.request;
    }

    public void setRequest(GenerationRequest generationRequest) {
        this.request = generationRequest;
    }

    public GeneratedQuestion request(GenerationRequest generationRequest) {
        this.setRequest(generationRequest);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GeneratedQuestion)) {
            return false;
        }
        return getId() != null && getId().equals(((GeneratedQuestion) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GeneratedQuestion{" +
            "id=" + getId() +
            ", statement='" + getStatement() + "'" +
            ", proposedChoices='" + getProposedChoices() + "'" +
            ", correctAnswer='" + getCorrectAnswer() + "'" +
            "}";
    }
}
