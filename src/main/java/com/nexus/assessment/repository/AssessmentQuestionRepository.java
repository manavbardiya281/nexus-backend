package com.nexus.assessment.repository;

import com.nexus.assessment.entity.AssessmentQuestion;
import com.nexus.entity.Technology;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {
    List<AssessmentQuestion> findByTechnology(Technology technology);
}
