package com.nexus.ai;

import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import com.nexus.common.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DefaultAiOrchestratorTest {

    @Test
    void testOrchestratorDelegatesToAgent() {
        AssessmentAgent agent = Mockito.mock(AssessmentAgent.class);
        DefaultAiOrchestrator orch = new DefaultAiOrchestrator(agent);

        Assessment a = Assessment.builder().id(1L).build();
        when(agent.analyze(any(Assessment.class), anyList(), anyMap())).thenReturn(null);

        // should not throw
        orch.analyzeAssessment(a, List.of(), Map.of());
        verify(agent, times(1)).analyze(any(Assessment.class), anyList(), anyMap());
    }

    @Test
    void testServiceHandlesAiFailure() {
        // Simulate AssessmentService behavior when orchestrator throws
        AssessmentAgent agent = Mockito.mock(AssessmentAgent.class);
        DefaultAiOrchestrator orch = new DefaultAiOrchestrator(agent);
        Assessment a = Assessment.builder().id(1L).build();
        try {
            when(agent.analyze(any(Assessment.class), anyList(), anyMap())).thenThrow(new RuntimeException("AI down"));
            // orchestrator will call agent and propagate exception
            assertThrows(RuntimeException.class, () -> orch.analyzeAssessment(a, List.of(), Map.of()));
        } catch (Exception ex) {
            fail("unexpected: " + ex.getMessage());
        }
    }
}
