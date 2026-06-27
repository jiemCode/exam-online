package sn.uam.exam.examservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Answer.
 */
@Entity
@Table(name = "answer")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Answer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Size(max = 2000)
    @Column(name = "free_text", length = 2000)
    private String freeText;

    @Column(name = "selected_choice_ids")
    private String selectedChoiceIds;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "answers", "quiz" }, allowSetters = true)
    private Submission submission;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Answer id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return this.questionId;
    }

    public Answer questionId(Long questionId) {
        this.setQuestionId(questionId);
        return this;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getFreeText() {
        return this.freeText;
    }

    public Answer freeText(String freeText) {
        this.setFreeText(freeText);
        return this;
    }

    public void setFreeText(String freeText) {
        this.freeText = freeText;
    }

    public String getSelectedChoiceIds() {
        return this.selectedChoiceIds;
    }

    public Answer selectedChoiceIds(String selectedChoiceIds) {
        this.setSelectedChoiceIds(selectedChoiceIds);
        return this;
    }

    public void setSelectedChoiceIds(String selectedChoiceIds) {
        this.selectedChoiceIds = selectedChoiceIds;
    }

    public Submission getSubmission() {
        return this.submission;
    }

    public void setSubmission(Submission submission) {
        this.submission = submission;
    }

    public Answer submission(Submission submission) {
        this.setSubmission(submission);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Answer)) {
            return false;
        }
        return getId() != null && getId().equals(((Answer) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Answer{" +
            "id=" + getId() +
            ", questionId=" + getQuestionId() +
            ", freeText='" + getFreeText() + "'" +
            ", selectedChoiceIds='" + getSelectedChoiceIds() + "'" +
            "}";
    }
}
