package sn.uam.exam.examservice.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.uam.exam.examservice.domain.Submission;

/**
 * Spring Data JPA repository for the Submission entity.
 */
@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    default Optional<Submission> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Submission> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Submission> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select submission from Submission submission left join fetch submission.quiz",
        countQuery = "select count(submission) from Submission submission"
    )
    Page<Submission> findAllWithToOneRelationships(Pageable pageable);

    @Query("select submission from Submission submission left join fetch submission.quiz")
    List<Submission> findAllWithToOneRelationships();

    @Query("select submission from Submission submission left join fetch submission.quiz where submission.id =:id")
    Optional<Submission> findOneWithToOneRelationships(@Param("id") Long id);
}
