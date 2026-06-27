package sn.uam.exam.aiservice.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.uam.exam.aiservice.domain.GenerationRequest;

/**
 * Spring Data JPA repository for the GenerationRequest entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GenerationRequestRepository extends JpaRepository<GenerationRequest, Long> {}
