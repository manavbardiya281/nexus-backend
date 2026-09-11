package com.nexus.assessment;

import com.nexus.assessment.dto.SubmitAssessmentRequest;
import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentQuestion;
import com.nexus.assessment.entity.AssessmentQuestionSelection;
import com.nexus.assessment.repository.AssessmentQuestionRepository;
import com.nexus.assessment.repository.AssessmentRepository;
import com.nexus.assessment.service.AssessmentService;
import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import com.nexus.entity.User;
import com.nexus.entity.UserSkill;
import com.nexus.repository.SkillRepository;
import com.nexus.repository.TechnologyRepository;
import com.nexus.repository.UserRepository;
import com.nexus.repository.UserSkillRepository;
import com.nexus.assessment.repository.AssessmentQuestionSelectionRepository;
import com.nexus.ai.AiOrchestrator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AssessmentServiceTest {

    private AssessmentRepository assessmentRepo;
    private AssessmentQuestionRepository questionRepo;
    private com.nexus.assessment.repository.AssessmentAnswerRepository answerRepo;
    private UserRepository userRepo;
    private TechnologyRepository techRepo;
    private UserSkillRepository userSkillRepo;
    private SkillRepository skillRepo;
    private AssessmentQuestionSelectionRepository selectionRepo;
    private AiOrchestrator aiOrchestrator;

    private AssessmentService service;

    @BeforeEach
    void setup() {
        assessmentRepo = Mockito.mock(AssessmentRepository.class);
        questionRepo = Mockito.mock(AssessmentQuestionRepository.class);
        answerRepo = Mockito.mock(com.nexus.assessment.repository.AssessmentAnswerRepository.class);
        userRepo = Mockito.mock(UserRepository.class);
        techRepo = Mockito.mock(TechnologyRepository.class);
        userSkillRepo = Mockito.mock(UserSkillRepository.class);
        skillRepo = Mockito.mock(SkillRepository.class);
        selectionRepo = Mockito.mock(AssessmentQuestionSelectionRepository.class);
        aiOrchestrator = Mockito.mock(AiOrchestrator.class);

        service = new AssessmentService(assessmentRepo, questionRepo, answerRepo, selectionRepo, userRepo, techRepo, userSkillRepo, skillRepo, aiOrchestrator);
    }

    @Test
    void testSubmitCalculatesScoresAndUpdatesUserSkill() {
        User u = User.builder().id(1L).email("a@b.com").name("Test").build();
        Technology t = Technology.builder().id(1L).name("Spring Boot").build();
        Skill s = Skill.builder().id(1L).name("REST API").technology(t).build();

        Assessment a = Assessment.builder().id(10L).user(u).technology(t).totalQuestions(2).build();

        AssessmentQuestion q1 = AssessmentQuestion.builder().id(100L).technology(t).skill(s).questionText("q1").options("A|B").correctOption("A").build();
        AssessmentQuestion q2 = AssessmentQuestion.builder().id(101L).technology(t).skill(s).questionText("q2").options("A|B").correctOption("B").build();

        AssessmentQuestionSelection sel1 = AssessmentQuestionSelection.builder().id(1L).assessment(a).question(q1).build();
        AssessmentQuestionSelection sel2 = AssessmentQuestionSelection.builder().id(2L).assessment(a).question(q2).build();

        when(assessmentRepo.findById(10L)).thenReturn(Optional.of(a));
        when(selectionRepo.findByAssessment(a)).thenReturn(List.of(sel1, sel2));
        when(skillRepo.findAll()).thenReturn(List.of(s));
        when(userSkillRepo.findByUserAndSkill(u, s)).thenReturn(Optional.empty());
        when(assessmentRepo.save(any())).thenReturn(a);

        SubmitAssessmentRequest req = new SubmitAssessmentRequest();
        SubmitAssessmentRequest.Answer ans1 = new SubmitAssessmentRequest.Answer(); ans1.setQuestionId(100L); ans1.setAnswer("A");
        SubmitAssessmentRequest.Answer ans2 = new SubmitAssessmentRequest.Answer(); ans2.setQuestionId(101L); ans2.setAnswer("A");
        req.setAnswers(List.of(ans1, ans2));

        var resp = service.submitAssessment(1L, 10L, req);
        // one correct out of 2 -> 50
        assertEquals(50.0, resp.getOverallScore());
        assertTrue(resp.getSkillScores().containsKey("REST API"));
        assertEquals(50.0, resp.getSkillScores().get("REST API"));

        // verify userSkillRepo.save was called
        verify(userSkillRepo, times(1)).save(any(UserSkill.class));

        // verify AI orchestrator called
        verify(aiOrchestrator, times(1)).analyzeAssessment(any(Assessment.class), anyList(), anyMap());
    }
}
