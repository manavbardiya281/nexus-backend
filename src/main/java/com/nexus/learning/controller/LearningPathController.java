package com.nexus.learning.controller;

import com.nexus.common.response.ApiResponse;
import com.nexus.learning.dto.GenerateLearningPathRequest;
import com.nexus.learning.dto.LearningPathDto;
import com.nexus.learning.service.LearningPathService;
import com.nexus.repository.UserRepository;
import com.nexus.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/learning-paths")
public class LearningPathController {

    private final LearningPathService service;
    private final UserRepository userRepository;

    public LearningPathController(LearningPathService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) return null;
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        return user == null ? null : user.getId();
    }

    @PostMapping("/generate")
    public ApiResponse<LearningPathDto> generate(@RequestBody GenerateLearningPathRequest req, Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        LearningPathDto dto = service.generateLearningPath(userId, req);
        return ApiResponse.ok("Generated", dto);
    }

    @GetMapping("/current")
    public ApiResponse<LearningPathDto> current(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        LearningPathDto dto = service.getCurrentLearningPath(userId);
        return ApiResponse.ok(dto);
    }

    @GetMapping("/{id}")
    public ApiResponse<LearningPathDto> getById(@PathVariable Long id, Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        if (userId == null) return ApiResponse.error("Unauthenticated");
        LearningPathDto dto = service.getById(userId, id);
        return ApiResponse.ok(dto);
    }
}
