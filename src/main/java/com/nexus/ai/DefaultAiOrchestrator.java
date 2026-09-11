package com.nexus.ai;

import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * The orchestrator delegates to specific agents. Keeps higher-level workflow independent
 * from the AI provider.
 */
@Service
public class DefaultAiOrchestrator implements AiOrchestrator {

    private final AssessmentAgent assessmentAgent;

    public DefaultAiOrchestrator(AssessmentAgent assessmentAgent) {
        this.assessmentAgent = assessmentAgent;
    }

    @Override
    public void analyzeAssessment(Assessment assessment, List<AssessmentAnswer> answers, Map<String, Double> skillScores) {
        // Delegate to the assessment agent (which will call AiClient internally)
        assessmentAgent.analyze(assessment, answers, skillScores);
        // Future: persist returned analysis or trigger recommendation generation
    }
}
