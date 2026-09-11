package com.nexus.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "skills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "technology_id")
    private Technology technology;

    private String name;

    private String difficulty;
}
