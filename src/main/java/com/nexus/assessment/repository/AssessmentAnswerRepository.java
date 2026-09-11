package com.nexus.assessment.repository;

import com.nexus.assessment.entity.AssessmentAnswer;
import com.nexus.assessment.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentAnswerRepository extends JpaRepository<AssessmentAnswer, Long> {
    List<AssessmentAnswer> findByAssessment(Assessment assessment);
}
