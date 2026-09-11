package com.nexus.assessment.entity;

import com.nexus.entity.Assessment; // will create Assessment entity in same package
import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "assessment_answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentAnswer {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assessment_id")
    private com.nexus.assessment.entity.Assessment assessment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id")
    private AssessmentQuestion question;

    private String selectedOption;

    private boolean correct;
}
