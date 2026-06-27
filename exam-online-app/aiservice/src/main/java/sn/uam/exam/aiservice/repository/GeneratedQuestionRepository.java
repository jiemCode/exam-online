package sn.uam.exam.aiservice.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.uam.exam.aiservice.domain.GeneratedQuestion;

/**
 * Spring Data JPA repository for the GeneratedQuestion entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GeneratedQuestionRepository extends JpaRepository<GeneratedQuestion, Long> {}
