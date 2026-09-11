package com.nexus.assessment.controller;

import com.nexus.assessment.dto.*;
import com.nexus.assessment.service.AssessmentService;
import com.nexus.common.response.ApiResponse;
import com.nexus.entity.User;
import com.nexus.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final UserRepository userRepository;

    public AssessmentController(AssessmentService assessmentService, UserRepository userRepository) {
        this.assessmentService = assessmentService;
        this.userRepository = userRepository;
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) return null;
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        return user == null ? null : user.getId();
    }

    @PostMapping("/start")
    public ApiResponse<StartAssessmentResponse> start(@Valid @RequestBody StartAssessmentRequest req, Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        StartAssessmentResponse resp = assessmentService.startAssessment(userId, req);
        return ApiResponse.ok("Assessment started", resp);
    }

    @GetMapping("/{id}/questions")
    public ApiResponse<List<QuestionDto>> getQuestions(@PathVariable Long id, Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        List<QuestionDto> qs = assessmentService.getQuestions(userId, id);
        return ApiResponse.ok(qs);
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<SubmitAssessmentResponse> submit(@PathVariable Long id, @Valid @RequestBody SubmitAssessmentRequest req, Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        SubmitAssessmentResponse resp = assessmentService.submitAssessment(userId, id, req);
        return ApiResponse.ok("Assessment submitted", resp);
    }
}
