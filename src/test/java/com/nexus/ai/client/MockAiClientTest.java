package com.nexus.ai.client;

import com.nexus.ai.dto.AiAssessmentRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MockAiClientTest {

    private final MockAiClient client = new MockAiClient();

    @Test
    void testDeterministicResponse() throws Exception {
        AiAssessmentRequest req = new AiAssessmentRequest();
        req.setUserId(1L);
        req.setUserName("Test");
        req.setTechnology("Spring Boot");
        req.setOverallScore(55.0);
        java.util.Map<String, Double> map = new java.util.HashMap<>();
        map.put("REST API", 80.0);
        map.put("JPA", 30.0);
        req.setSkillScores(map);

        String json = client.generateAssessment(req);
        assertNotNull(json);
        assertTrue(json.contains("INTERMEDIATE") || json.contains("BEGINNER") || json.contains("ADVANCED"));
    }
}
