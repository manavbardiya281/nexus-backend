package com.nexus.assessment.service;

import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.entity.AssessmentAnswer;
import com.nexus.assessment.entity.AssessmentQuestion;
import com.nexus.assessment.entity.AssessmentQuestionSelection;
import com.nexus.assessment.repository.AssessmentAnswerRepository;
import com.nexus.assessment.repository.AssessmentQuestionRepository;
import com.nexus.assessment.repository.AssessmentQuestionSelectionRepository;
import com.nexus.assessment.repository.AssessmentRepository;
import com.nexus.assessment.dto.*;
import com.nexus.common.exception.ApiException;
import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import com.nexus.entity.User;
import com.nexus.entity.UserSkill;
import com.nexus.repository.SkillRepository;
import com.nexus.repository.TechnologyRepository;
import com.nexus.repository.UserRepository;
import com.nexus.repository.UserSkillRepository;
import com.nexus.ai.AiOrchestrator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AssessmentService {

    private final AssessmentRepository assessmentRepo;
    private final AssessmentQuestionRepository questionRepo;
    private final AssessmentAnswerRepository answerRepo;
    private final AssessmentQuestionSelectionRepository selectionRepo;
    private final UserRepository userRepo;
    private final TechnologyRepository techRepo;
    private final UserSkillRepository userSkillRepo;
    private final SkillRepository skillRepo;
    private final AiOrchestrator aiOrchestrator;

    public AssessmentService(AssessmentRepository assessmentRepo,
                             AssessmentQuestionRepository questionRepo,
                             AssessmentAnswerRepository answerRepo,
                             AssessmentQuestionSelectionRepository selectionRepo,
                             UserRepository userRepo,
                             TechnologyRepository techRepo,
                             UserSkillRepository userSkillRepo,
                             SkillRepository skillRepo,
                             AiOrchestrator aiOrchestrator) {
        this.assessmentRepo = assessmentRepo;
        this.questionRepo = questionRepo;
        this.answerRepo = answerRepo;
        this.selectionRepo = selectionRepo;
        this.userRepo = userRepo;
        this.techRepo = techRepo;
        this.userSkillRepo = userSkillRepo;
        this.skillRepo = skillRepo;
        this.aiOrchestrator = aiOrchestrator;
    }

    public StartAssessmentResponse startAssessment(Long userId, StartAssessmentRequest req) {
        User user = userRepo.findById(userId).orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Technology tech = techRepo.findById(req.getTechnologyId()).orElseThrow(() -> new ApiException("Technology not found", HttpStatus.NOT_FOUND));

        List<AssessmentQuestion> pool = questionRepo.findByTechnology(tech);
        if (pool.isEmpty()) throw new ApiException("No questions available for technology", HttpStatus.BAD_REQUEST);

        Collections.shuffle(pool);
        int total = Math.min(req.getTotalQuestions(), pool.size());
        Assessment assessment = Assessment.builder()
                .user(user)
                .technology(tech)
                .createdAt(LocalDateTime.now())
                .totalQuestions(total)
                .durationMinutes(req.getDurationMinutes())
                .status(com.nexus.assessment.AssessmentStatus.DRAFT)
                .build();
        assessment = assessmentRepo.save(assessment);

        // Persist selected questions for this assessment so subsequent calls return the same set.
        List<AssessmentQuestion> chosen = pool.stream().limit(total).collect(Collectors.toList());
        List<AssessmentQuestionSelection> selections = new ArrayList<>();
        for (AssessmentQuestion q : chosen) {
            AssessmentQuestionSelection s = AssessmentQuestionSelection.builder()
                    .assessment(assessment)
                    .question(q)
                    .build();
            selections.add(s);
        }
        selectionRepo.saveAll(selections);

        return new StartAssessmentResponse(assessment.getId(), tech.getName(), total, req.getDurationMinutes());
    }

    public List<QuestionDto> getQuestions(Long userId, Long assessmentId) {
        Assessment assessment = assessmentRepo.findById(assessmentId).orElseThrow(() -> new ApiException("Assessment not found", HttpStatus.NOT_FOUND));
        if (!Objects.equals(assessment.getUser().getId(), userId)) throw new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED);

        List<AssessmentQuestionSelection> selections = selectionRepo.findByAssessment(assessment);
        if (selections.isEmpty()) {
            // Fallback: select at runtime (but ideally startAssessment already selected and persisted)
            List<AssessmentQuestion> pool = questionRepo.findByTechnology(assessment.getTechnology());
            Collections.shuffle(pool);
            selections = pool.stream().limit(assessment.getTotalQuestions()).map(q -> AssessmentQuestionSelection.builder().question(q).assessment(assessment).build()).collect(Collectors.toList());
        }

        return selections.stream().map(sel -> {
            AssessmentQuestion q = sel.getQuestion();
            return new QuestionDto(q.getId(), q.getQuestionText(), Arrays.asList(q.getOptions().split("\\|")), q.getSkill().getName());
        }).collect(Collectors.toList());
    }

    @Transactional
    public SubmitAssessmentResponse submitAssessment(Long userId, Long assessmentId, SubmitAssessmentRequest req) {
        Assessment assessment = assessmentRepo.findById(assessmentId).orElseThrow(() -> new ApiException("Assessment not found", HttpStatus.NOT_FOUND));
        if (!Objects.equals(assessment.getUser().getId(), userId)) throw new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED);
        if (assessment.getStatus() == com.nexus.assessment.AssessmentStatus.SUBMITTED) throw new ApiException("Assessment already submitted", HttpStatus.BAD_REQUEST);

        // Use persisted selected questions
        List<AssessmentQuestionSelection> selections = selectionRepo.findByAssessment(assessment);
        if (selections.isEmpty()) throw new ApiException("No questions selected for this assessment", HttpStatus.BAD_REQUEST);

        Map<Long, AssessmentQuestion> questionMap = selections.stream().map(AssessmentQuestionSelection::getQuestion).collect(Collectors.toMap(AssessmentQuestion::getId, q -> q));

        // Validate that submitted answers match the selection
        Set<Long> selectedIds = questionMap.keySet();
        Set<Long> submittedIds = req.getAnswers().stream().map(a -> a.getQuestionId()).collect(Collectors.toSet());
        if (submittedIds.size() != selectedIds.size() || !selectedIds.equals(submittedIds)) {
            throw new ApiException("Submitted answers do not match the assessment questions", HttpStatus.BAD_REQUEST);
        }

        int total = assessment.getTotalQuestions() == null ? req.getAnswers().size() : assessment.getTotalQuestions();
        int correct = 0;

        Map<String, int[]> skillCounts = new HashMap<>(); // skillName -> [correctCount, totalCount]

        List<AssessmentAnswer> savedAnswers = new ArrayList<>();
        for (SubmitAssessmentRequest.Answer a : req.getAnswers()) {
            AssessmentQuestion q = questionMap.get(a.getQuestionId());
            if (q == null) continue; // should not happen due to validation above
            boolean isCorrect = q.getCorrectOption() != null && q.getCorrectOption().equalsIgnoreCase(a.getAnswer());
            if (isCorrect) correct++;

            String skillName = q.getSkill().getName();
            int[] counts = skillCounts.getOrDefault(skillName, new int[]{0,0});
            if (isCorrect) counts[0]++;
            counts[1]++;
            skillCounts.put(skillName, counts);

            AssessmentAnswer ans = AssessmentAnswer.builder()
                    .assessment(assessment)
                    .question(q)
                    .selectedOption(a.getAnswer())
                    .correct(isCorrect)
                    .build();
            savedAnswers.add(ans);
        }

        answerRepo.saveAll(savedAnswers);

        double overallScore = total == 0 ? 0.0 : ((double) correct / (double) total) * 100.0;

        Map<String, Double> skillScores = new HashMap<>();
        for (Map.Entry<String,int[]> e : skillCounts.entrySet()) {
            String skillName = e.getKey();
            int[] counts = e.getValue();
            double sscore = counts[1] == 0 ? 0.0 : ((double) counts[0] / (double) counts[1]) * 100.0;
            skillScores.put(skillName, sscore);

            // Update user_skills using skill entity directly
            Skill skill = null;
            // find the skill entity among the selected questions
            for (AssessmentQuestionSelection sel : selections) {
                if (sel.getQuestion().getSkill().getName().equals(skillName)) {
                    skill = sel.getQuestion().getSkill();
                    break;
                }
            }
            if (skill == null) continue;

            Optional<UserSkill> existing = userSkillRepo.findByUserAndSkill(assessment.getUser(), skill);
            if (existing.isPresent()) {
                UserSkill us = existing.get();
                double old = us.getScore() == null ? 0.0 : us.getScore().doubleValue();
                double blended = old * 0.6 + sscore * 0.4;
                us.setScore(java.math.BigDecimal.valueOf(blended));
                us.setLastUpdated(LocalDateTime.now());
                userSkillRepo.save(us);
            } else {
                UserSkill us = UserSkill.builder()
                        .user(assessment.getUser())
                        .skill(skill)
                        .score(java.math.BigDecimal.valueOf(sscore))
                        .confidence(java.math.BigDecimal.valueOf(0))
                        .lastUpdated(LocalDateTime.now())
                        .build();
                userSkillRepo.save(us);
            }
        }

        assessment.setOverallScore(overallScore);
        assessment.setSubmittedAt(LocalDateTime.now());
        assessment.setStatus(com.nexus.assessment.AssessmentStatus.SUBMITTED);
        assessmentRepo.save(assessment);

        // Extension point: call AI orchestrator for richer analysis and recommendations
        try {
            aiOrchestrator.analyzeAssessment(assessment, savedAnswers, skillScores);
        } catch (Exception ex) {
            // Swallow exceptions from AI so assessment flow is not blocked; log in real app
            System.err.println("AI analysis failed: " + ex.getMessage());
        }

        return new SubmitAssessmentResponse(overallScore, skillScores);
    }
}
