package com.nexus.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class SubmitAssessmentResponse {
    private Double overallScore;
    private Map<String, Double> skillScores;
}
