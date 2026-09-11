package com.nexus.ai.client;

import com.nexus.ai.dto.AiAssessmentRequest;

public interface AiClient {
    /**
     * Generate AI output for an assessment request. Returns a JSON string.
     */
    String generateAssessment(AiAssessmentRequest request) throws Exception;
}
