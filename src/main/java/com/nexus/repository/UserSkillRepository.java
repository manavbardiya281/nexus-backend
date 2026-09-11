package com.nexus.repository;

import com.nexus.entity.UserSkill;
import com.nexus.entity.User;
import com.nexus.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    Optional<UserSkill> findByUserAndSkill(User user, Skill skill);
    List<UserSkill> findByUser(User user);
}
