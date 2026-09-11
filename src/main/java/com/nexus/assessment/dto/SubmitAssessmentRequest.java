package com.nexus.assessment.dto;

import lombok.Data;

import java.util.List;

@Data
public class SubmitAssessmentRequest {
    private List<Answer> answers;

    @Data
    public static class Answer {
        private Long questionId;
        private String answer; // selected option key (e.g., "A")
    }
}
