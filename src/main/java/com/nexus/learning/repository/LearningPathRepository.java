package com.nexus.learning.repository;

import com.nexus.learning.entity.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {
    Optional<LearningPath> findTopByUserIdAndTechnologyIdOrderByCreatedAtDesc(Long userId, Long technologyId);
    boolean existsByUserIdAndTechnologyId(Long userId, Long technologyId);
}
