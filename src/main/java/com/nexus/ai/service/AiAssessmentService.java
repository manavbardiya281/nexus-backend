package com.nexus.ai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.ai.entity.AiAssessment;
import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.ai.repository.AiAssessmentRepository;
import com.nexus.assessment.entity.Assessment;
import com.nexus.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AiAssessmentService {

    private final AiAssessmentRepository repo;
    private final ObjectMapper mapper = new ObjectMapper();

    public AiAssessmentService(AiAssessmentRepository repo) {
        this.repo = repo;
    }

    public AiAssessment persistAnalysis(Assessment assessment, AiAssessmentResponse resp) {
        AiAssessment a = AiAssessment.builder()
                .assessmentId(assessment.getId())
                .userId(assessment.getUser().getId())
                .technologyId(assessment.getTechnology().getId())
                .level(resp.getLevel())
                .nextTopic(resp.getNextTopic())
                .createdAt(LocalDateTime.now())
                .build();
        try {
            a.setStrengthsJson(mapper.writeValueAsString(resp.getStrengths()));
            a.setWeaknessesJson(mapper.writeValueAsString(resp.getWeaknesses()));
            a.setRecommendedTopicsJson(mapper.writeValueAsString(resp.getRecommendedTopics()));
        } catch (Exception ex) {
            throw new ApiException("Failed to serialize AI response", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return repo.save(a);
    }

    public Optional<AiAssessmentResponse> getLatestForUserAndTechnology(Long userId, Long technologyId) {
        return repo.findTopByUserIdAndTechnologyIdOrderByCreatedAtDesc(userId, technologyId)
                .map(this::toDto);
    }

    public Optional<AiAssessmentResponse> getByAssessmentId(Long assessmentId) {
        return repo.findByAssessmentId(assessmentId).map(this::toDto);
    }

    private AiAssessmentResponse toDto(AiAssessment a) {
        try {
            List<String> strengths = mapper.readValue(a.getStrengthsJson(), new TypeReference<List<String>>(){});
            List<String> weaknesses = mapper.readValue(a.getWeaknessesJson(), new TypeReference<List<String>>(){});
            List<String> recs = mapper.readValue(a.getRecommendedTopicsJson(), new TypeReference<List<String>>(){});
            AiAssessmentResponse r = new AiAssessmentResponse(a.getLevel(), strengths, weaknesses, recs, a.getNextTopic());
            return r;
        } catch (Exception ex) {
            throw new ApiException("Failed to deserialize AI assessment", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
