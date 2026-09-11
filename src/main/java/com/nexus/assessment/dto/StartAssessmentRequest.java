package com.nexus.assessment.dto;

import lombok.Data;

@Data
public class StartAssessmentRequest {
    private Long technologyId;
    private Integer totalQuestions = 5;
    private Integer durationMinutes = 10;
}
