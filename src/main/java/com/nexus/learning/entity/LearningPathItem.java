package com.nexus.learning.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "learning_path_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPathItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "learning_path_id")
    private LearningPath learningPath;

    private Long skillId;

    private String topic;

    private Integer sequenceNo;

    private String status; // e.g., PENDING, COMPLETED

    private BigDecimal score;
}
