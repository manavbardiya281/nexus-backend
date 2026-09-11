package com.nexus.repository;

import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByTechnology(Technology technology);
}
