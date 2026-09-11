package com.nexus.assessment.repository;

import com.nexus.assessment.entity.AssessmentQuestionSelection;
import com.nexus.assessment.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentQuestionSelectionRepository extends JpaRepository<AssessmentQuestionSelection, Long> {
    List<AssessmentQuestionSelection> findByAssessment(Assessment assessment);
}
