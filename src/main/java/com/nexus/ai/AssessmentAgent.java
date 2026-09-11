package com.nexus.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.ai.client.AiClient;
import com.nexus.ai.dto.AiAssessmentRequest;
import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import com.nexus.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The AssessmentAgent formats the assessment data for the AI, calls the configured AiClient,
 * parses the response and validates it.
 */
@Component
public class AssessmentAgent {

    private final AiClient aiClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public AssessmentAgent(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public AiAssessmentResponse analyze(Assessment assessment, List<AssessmentAnswer> answers, java.util.Map<String, Double> skillScores) {
        try {
            AiAssessmentRequest req = new AiAssessmentRequest();
            req.setUserId(assessment.getUser().getId());
            req.setUserName(assessment.getUser().getName());
            req.setTechnology(assessment.getTechnology().getName());
            req.setOverallScore(assessment.getOverallScore());
            req.setSkillScores(skillScores);

            String json = aiClient.generateAssessment(req);
            AiAssessmentResponse resp = mapper.readValue(json, AiAssessmentResponse.class);

            validateResponse(resp);
            return resp;
        } catch (ApiException ae) {
            throw ae;
        } catch (Exception ex) {
            throw new ApiException("AI analysis failed: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void validateResponse(AiAssessmentResponse resp) {
        if (resp == null) throw new ApiException("AI returned empty response", HttpStatus.INTERNAL_SERVER_ERROR);
        if (resp.getLevel() == null || resp.getLevel().isBlank()) throw new ApiException("AI response missing 'level'", HttpStatus.INTERNAL_SERVER_ERROR);
        if (resp.getRecommendedTopics() == null) throw new ApiException("AI response missing 'recommendedTopics'", HttpStatus.INTERNAL_SERVER_ERROR);
        if (resp.getNextTopic() == null || resp.getNextTopic().isBlank()) throw new ApiException("AI response missing 'nextTopic'", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
