package com.nexus.learning.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_paths")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPath {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long technologyId;

    private String title;

    private boolean generatedByAi = true;

    private LocalDateTime createdAt = LocalDateTime.now();
}
