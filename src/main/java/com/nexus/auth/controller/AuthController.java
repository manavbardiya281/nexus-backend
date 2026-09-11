package com.nexus.auth.controller;

import com.nexus.auth.dto.AuthResponse;
import com.nexus.auth.dto.LoginRequest;
import com.nexus.auth.dto.RegisterRequest;
import com.nexus.auth.dto.UserProfileDto;
import com.nexus.auth.service.AuthService;
import com.nexus.common.response.ApiResponse;
import com.nexus.entity.User;
import com.nexus.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        AuthResponse resp = authService.register(req);
        return ApiResponse.ok("Registered", resp);
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        AuthResponse resp = authService.login(req);
        return ApiResponse.ok("Authenticated", resp);
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileDto> me(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ApiResponse.error("Unauthenticated");
        }

        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) return ApiResponse.error("User not found");

        UserProfileDto dto = new UserProfileDto(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
        return ApiResponse.ok(dto);
    }
}
