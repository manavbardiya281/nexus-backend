package com.nexus.ai.repository;

import com.nexus.ai.entity.AiAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiAssessmentRepository extends JpaRepository<AiAssessment, Long> {
    Optional<AiAssessment> findTopByUserIdAndTechnologyIdOrderByCreatedAtDesc(Long userId, Long technologyId);
    Optional<AiAssessment> findByAssessmentId(Long assessmentId);
}
