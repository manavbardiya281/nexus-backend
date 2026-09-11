package com.nexus.ai.dto;

import lombok.Data;

import java.util.Map;

@Data
public class AiAssessmentRequest {
    private Long userId;
    private String userName;
    private String technology;
    private Double overallScore;
    private Map<String, Double> skillScores;
    // optional precomputed strengths/weaknesses
}
