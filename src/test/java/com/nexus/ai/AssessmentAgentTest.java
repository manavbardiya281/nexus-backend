package com.nexus.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.ai.client.AiClient;
import com.nexus.ai.dto.AiAssessmentRequest;
import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import com.nexus.assessment.entity.AssessmentQuestion;
import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import com.nexus.entity.User;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AssessmentAgentTest {

    @Test
    void testAnalyzeParsesValidResponse() throws Exception {
        AiClient mockClient = Mockito.mock(AiClient.class);
        AssessmentAgent agent = new AssessmentAgent(mockClient);
        Assessment assessment = Assessment.builder().id(1L).user(User.builder().id(1L).name("T").build()).technology(Technology.builder().name("Spring").build()).overallScore(50.0).build();
        AssessmentQuestion q = AssessmentQuestion.builder().id(1L).skill(Skill.builder().name("REST").build()).build();
        AssessmentAnswer ans = AssessmentAnswer.builder().question(q).selectedOption("A").correct(true).build();

        AiAssessmentResponse resp = new AiAssessmentResponse("INTERMEDIATE", List.of("REST"), List.of("JPA"), List.of("JPA Basics"), "JPA Basics");
        ObjectMapper mapper = new ObjectMapper();
        when(mockClient.generateAssessment(any(AiAssessmentRequest.class))).thenReturn(mapper.writeValueAsString(resp));

        AiAssessmentResponse out = agent.analyze(assessment, List.of(ans), Map.of("REST", 80.0, "JPA", 20.0));
        assertEquals("INTERMEDIATE", out.getLevel());
        assertTrue(out.getRecommendedTopics().size() > 0);
    }

    @Test
    void testMalformedResponseThrows() throws Exception {
        AiClient mockClient = Mockito.mock(AiClient.class);
        AssessmentAgent agent = new AssessmentAgent(mockClient);
        Assessment assessment = Assessment.builder().id(1L).user(User.builder().id(1L).name("T").build()).technology(Technology.builder().name("Spring").build()).overallScore(50.0).build();
        AssessmentQuestion q = AssessmentQuestion.builder().id(1L).skill(Skill.builder().name("REST").build()).build();
        AssessmentAnswer ans = AssessmentAnswer.builder().question(q).selectedOption("A").correct(true).build();

        when(mockClient.generateAssessment(any(AiAssessmentRequest.class))).thenReturn("{\"invalid\":\"json\"}");

        try {
            agent.analyze(assessment, List.of(ans), Map.of("REST", 80.0));
            fail("Expected ApiException due to malformed response");
        } catch (com.nexus.common.exception.ApiException ex) {
            // expected
        }
    }
}
