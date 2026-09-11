package com.nexus.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.ai.dto.AiAssessmentRequest;
import com.nexus.ai.dto.AiAssessmentResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Deterministic mock AI client that returns structured JSON based on the input.
 */
@Service
public class MockAiClient implements AiClient {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String generateAssessment(AiAssessmentRequest request) throws Exception {
        // Determine level from overallScore
        double overall = request.getOverallScore() == null ? 0.0 : request.getOverallScore();
        String level;
        if (overall >= 70) level = "ADVANCED";
        else if (overall >= 40) level = "INTERMEDIATE";
        else level = "BEGINNER";

        // strengths: skills with score >= 70
        List<String> strengths = request.getSkillScores().entrySet().stream()
                .filter(e -> e.getValue() >= 70.0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // weaknesses: skills with score < 40
        List<String> weaknesses = request.getSkillScores().entrySet().stream()
                .filter(e -> e.getValue() < 40.0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<String> recommended = new ArrayList<>();
        // Recommend weakness topics first; if none, recommend next skill to advance
        if (!weaknesses.isEmpty()) {
            recommended.addAll(weaknesses.stream().map(s -> s + " Basics").collect(Collectors.toList()));
        } else if (!strengths.isEmpty()) {
            recommended.add(strengths.get(0) + " Advanced Topics");
        } else {
            // default recommendation
            recommended.add(request.getTechnology() + " Fundamentals");
        }

        String nextTopic = recommended.isEmpty() ? request.getTechnology() + " Basics" : recommended.get(0);

        AiAssessmentResponse resp = new AiAssessmentResponse(level, strengths, weaknesses, recommended, nextTopic);
        return mapper.writeValueAsString(resp);
    }
}
