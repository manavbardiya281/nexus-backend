package com.nexus.ai;

import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;

import java.util.List;
import java.util.Map;

public interface AiOrchestrator {
    /**
     * Analyze assessment results and optionally produce recommendations.
     * This is a lightweight extension point; the implementation may persist recommendations
     * or call downstream services.
     */
    void analyzeAssessment(Assessment assessment, List<AssessmentAnswer> answers, Map<String, Double> skillScores);
}
