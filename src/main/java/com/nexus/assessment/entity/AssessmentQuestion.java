package com.nexus.assessment.entity;

import com.nexus.entity.Technology;
import com.nexus.entity.Skill;
import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "assessment_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentQuestion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "technology_id")
    private Technology technology;

    @ManyToOne(optional = false)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(columnDefinition = "TEXT")
    private String questionText;

    /**
     * Options stored as pipe-separated values e.g. "A|B|C|D"
     */
    @Column(columnDefinition = "TEXT")
    private String options;

    /**
     * The correct option key (e.g., "A"). Stored but never exposed via API.
     */
    private String correctOption;

    private String difficulty;
}
