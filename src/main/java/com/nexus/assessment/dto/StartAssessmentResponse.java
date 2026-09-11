package com.nexus.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StartAssessmentResponse {
    private Long assessmentId;
    private String technology;
    private Integer totalQuestions;
    private Integer durationMinutes;
}
