package com.nexus.learning.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class LearningPathItemDto {
    private Long id;
    private Long skillId;
    private String topic;
    private Integer sequenceNo;
    private String status;
    private BigDecimal score;
}
