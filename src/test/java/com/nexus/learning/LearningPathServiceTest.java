package com.nexus.learning;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.nexus.learning.service.LearningPathService;
import com.nexus.learning.repository.LearningPathRepository;
import com.nexus.learning.repository.LearningPathItemRepository;
import com.nexus.repository.UserRepository;
import com.nexus.repository.UserSkillRepository;
import com.nexus.repository.SkillRepository;
import com.nexus.ai.service.AiAssessmentService;
import com.nexus.assessment.repository.AssessmentRepository;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class LearningPathServiceTest {

    private LearningPathService service;
    private com.nexus.learning.repository.LearningPathRepository pathRepo;
    private com.nexus.learning.repository.LearningPathItemRepository itemRepo;
    private com.nexus.repository.UserRepository userRepo;
    private com.nexus.repository.UserSkillRepository userSkillRepo;
    private com.nexus.repository.SkillRepository skillRepo;
    private com.nexus.ai.service.AiAssessmentService aiAssessmentService;
    private com.nexus.assessment.repository.AssessmentRepository assessmentRepo;

    @BeforeEach
    void setup() {
        pathRepo = Mockito.mock(LearningPathRepository.class);
        itemRepo = Mockito.mock(LearningPathItemRepository.class);
        userRepo = Mockito.mock(UserRepository.class);
        userSkillRepo = Mockito.mock(UserSkillRepository.class);
        skillRepo = Mockito.mock(SkillRepository.class);
        aiAssessmentService = Mockito.mock(AiAssessmentService.class);
        assessmentRepo = Mockito.mock(AssessmentRepository.class);

        service = new LearningPathService(pathRepo, itemRepo, userRepo, userSkillRepo, skillRepo, (com.nexus.ai.service.AiAssessmentService) aiAssessmentService, assessmentRepo);
    }

    @Test
    void testGenerateLearningPathRequiresTechnology() {
        Exception ex = assertThrows(RuntimeException.class, () -> service.generateLearningPath(1L, new com.nexus.learning.dto.GenerateLearningPathRequest()));
    }
}
