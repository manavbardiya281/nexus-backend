package com.nexus.learning.repository;

import com.nexus.learning.entity.LearningPathItem;
import com.nexus.learning.entity.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningPathItemRepository extends JpaRepository<LearningPathItem, Long> {
    List<LearningPathItem> findByLearningPath(LearningPath path);
}
