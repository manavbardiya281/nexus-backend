package com.nexus.ai.service;

import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.ai.entity.AiAssessment;
import com.nexus.ai.repository.AiAssessmentRepository;
import com.nexus.assessment.entity.Assessment;
import com.nexus.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AiAssessmentServiceWithOwnership extends AiAssessmentService {

    private final AiAssessmentRepository repo;

    public AiAssessmentServiceWithOwnership(AiAssessmentRepository repo) {
        super(repo);
        this.repo = repo;
    }

    public Optional<AiAssessment> getEntityByAssessmentId(Long assessmentId) {
        return repo.findByAssessmentId(assessmentId);
    }

    public Optional<AiAssessment> getLatestEntityForUserAndTechnology(Long userId, Long technologyId) {
        return repo.findTopByUserIdAndTechnologyIdOrderByCreatedAtDesc(userId, technologyId);
    }
}
