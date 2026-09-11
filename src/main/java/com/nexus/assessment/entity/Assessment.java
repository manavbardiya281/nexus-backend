package com.nexus.assessment.entity;

import com.nexus.entity.Technology;
import com.nexus.entity.User;
import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "technology_id")
    private Technology technology;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime submittedAt;

    private Integer totalQuestions;

    private Integer durationMinutes;

    private Double overallScore;

    @Enumerated(EnumType.STRING)
    private com.nexus.assessment.AssessmentStatus status = com.nexus.assessment.AssessmentStatus.DRAFT;
}
