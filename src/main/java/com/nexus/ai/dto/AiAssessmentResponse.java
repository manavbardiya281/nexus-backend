package com.nexus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AiAssessmentResponse {
    private String level;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> recommendedTopics;
    private String nextTopic;
}
