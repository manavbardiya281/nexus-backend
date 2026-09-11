package com.nexus.learning.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class LearningPathDto {
    private Long id;
    private Long userId;
    private Long technologyId;
    private String title;
    private boolean generatedByAi;
    private LocalDateTime createdAt;
    private List<LearningPathItemDto> items;
}
