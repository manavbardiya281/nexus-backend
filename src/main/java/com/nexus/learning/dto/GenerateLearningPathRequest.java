package com.nexus.learning.dto;

import lombok.Data;

import java.util.List;

@Data
public class GenerateLearningPathRequest {
    private Long technologyId;
    private boolean regenerate = false;
}
