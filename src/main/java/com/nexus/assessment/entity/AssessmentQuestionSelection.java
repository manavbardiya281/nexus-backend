package com.nexus.assessment.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "assessment_question_selections", uniqueConstraints = {@UniqueConstraint(columnNames = {"assessment_id","question_id"})})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentQuestionSelection {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assessment_id")
    private com.nexus.assessment.entity.Assessment assessment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private com.nexus.assessment.entity.AssessmentQuestion question;
}
