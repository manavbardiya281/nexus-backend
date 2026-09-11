package com.nexus.ai.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long assessmentId;

    private Long userId;

    private Long technologyId;

    private String level;

    @Column(columnDefinition = "TEXT")
    private String strengthsJson;

    @Column(columnDefinition = "TEXT")
    private String weaknessesJson;

    @Column(columnDefinition = "TEXT")
    private String recommendedTopicsJson;

    private String nextTopic;

    private LocalDateTime createdAt = LocalDateTime.now();
}
