package com.nexus.ai;

import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MockAiOrchestrator implements AiOrchestrator {

    @Override
    public void analyzeAssessment(Assessment assessment, List<AssessmentAnswer> answers, Map<String, Double> skillScores) {
        // Mock implementation: just print a summary. Real implementation would call an LLM.
        System.out.println("[MockAiOrchestrator] Analyzing assessment " + assessment.getId());
        System.out.println("Overall answers: " + answers.size());
        System.out.println("Skill scores: " + skillScores);
        // No-op for now.
    }
}
