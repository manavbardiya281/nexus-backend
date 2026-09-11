package com.nexus.ai.controller;

import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.ai.entity.AiAssessment;
import com.nexus.ai.service.AiAssessmentServiceWithOwnership;
import com.nexus.ai.service.AiAssessmentService;
import com.nexus.common.response.ApiResponse;
import com.nexus.repository.UserRepository;
import com.nexus.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/assessments")
public class AiAssessmentControllerWithOwnership extends AiAssessmentController {

    private final AiAssessmentServiceWithOwnership serviceWithOwnership;
    private final UserRepository userRepository;

    public AiAssessmentControllerWithOwnership(AiAssessmentService aiAssessmentService, AiAssessmentServiceWithOwnership serviceWithOwnership, UserRepository userRepository) {
        super(aiAssessmentService, userRepository);
        this.serviceWithOwnership = serviceWithOwnership;
        this.userRepository = userRepository;
    }

    @GetMapping("/{assessmentId}/ai-analysis")
    public ApiResponse<AiAssessmentResponse> getAiAnalysis(@PathVariable Long assessmentId, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) return ApiResponse.error("Unauthenticated");
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) return ApiResponse.error("Unauthenticated");

        Optional<AiAssessment> ent = serviceWithOwnership.getEntityByAssessmentId(assessmentId);
        if (ent.isEmpty()) return ApiResponse.error("AI analysis not found");
        AiAssessment a = ent.get();
        if (!a.getUserId().equals(user.getId())) return ApiResponse.error("Unauthorized");

        // reuse base logic to convert to DTO
        Optional<AiAssessmentResponse> dto = super.aiAssessmentService.getByAssessmentId(assessmentId);
        if (dto.isEmpty()) return ApiResponse.error("AI analysis not found");
        return ApiResponse.ok(dto.get());
    }
}
