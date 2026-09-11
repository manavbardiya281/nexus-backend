package com.nexus.learning.service;

import com.nexus.ai.dto.AiAssessmentResponse;
import com.nexus.ai.service.AiAssessmentService;
import com.nexus.assessment.entity.Assessment;
import com.nexus.assessment.repository.AssessmentRepository;
import com.nexus.common.exception.ApiException;
import com.nexus.entity.Skill;
import com.nexus.entity.User;
import com.nexus.entity.UserSkill;
import com.nexus.learning.dto.GenerateLearningPathRequest;
import com.nexus.learning.dto.LearningPathDto;
import com.nexus.learning.dto.LearningPathItemDto;
import com.nexus.learning.entity.LearningPath;
import com.nexus.learning.entity.LearningPathItem;
import com.nexus.learning.repository.LearningPathItemRepository;
import com.nexus.learning.repository.LearningPathRepository;
import com.nexus.repository.SkillRepository;
import com.nexus.repository.UserSkillRepository;
import com.nexus.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LearningPathService {

    private final LearningPathRepository pathRepo;
    private final LearningPathItemRepository itemRepo;
    private final UserRepository userRepo;
    private final UserSkillRepository userSkillRepo;
    private final SkillRepository skillRepo;
    private final AiAssessmentService aiAssessmentService;
    private final AssessmentRepository assessmentRepo;

    public LearningPathService(LearningPathRepository pathRepo,
                               LearningPathItemRepository itemRepo,
                               UserRepository userRepo,
                               UserSkillRepository userSkillRepo,
                               SkillRepository skillRepo,
                               AiAssessmentService aiAssessmentService,
                               AssessmentRepository assessmentRepo) {
        this.pathRepo = pathRepo;
        this.itemRepo = itemRepo;
        this.userRepo = userRepo;
        this.userSkillRepo = userSkillRepo;
        this.skillRepo = skillRepo;
        this.aiAssessmentService = aiAssessmentService;
        this.assessmentRepo = assessmentRepo;
    }

    @Transactional
    public LearningPathDto generateLearningPath(Long userId, GenerateLearningPathRequest req) {
        User user = userRepo.findById(userId).orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        if (req.getTechnologyId() == null) throw new ApiException("technologyId required", HttpStatus.BAD_REQUEST);

        if (!req.isRegenerate() && pathRepo.existsByUserIdAndTechnologyId(userId, req.getTechnologyId())) {
            throw new ApiException("Learning path already exists for this technology. Use regenerate=true to force.", HttpStatus.BAD_REQUEST);
        }

        // Gather user skills for the technology
        List<UserSkill> userSkills = userSkillRepo.findByUser(user);
        List<UserSkill> techSkills = userSkills.stream()
                .filter(us -> us.getSkill() != null && us.getSkill().getTechnology() != null && Objects.equals(us.getSkill().getTechnology().getId(), req.getTechnologyId()))
                .collect(Collectors.toList());

        // If no skills recorded, fallback to all skills for technology
        List<Skill> allSkills = skillRepo.findAll().stream()
                .filter(s -> s.getTechnology() != null && Objects.equals(s.getTechnology().getId(), req.getTechnologyId()))
                .collect(Collectors.toList());

        Map<Long, Double> skillScoreMap = new HashMap<>();
        for (UserSkill us : techSkills) {
            skillScoreMap.put(us.getSkill().getId(), us.getScore() == null ? 0.0 : us.getScore().doubleValue());
        }
        for (Skill s : allSkills) {
            skillScoreMap.putIfAbsent(s.getId(), 0.0);
        }

        // Identify weak skills (score < 40) per deterministic rules
        List<Long> weakSkillIds = skillScoreMap.entrySet().stream()
                .filter(e -> e.getValue() < 40.0)
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // If no weak skills, pick lowest scoring skills
        if (weakSkillIds.isEmpty()) {
            weakSkillIds = skillScoreMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .limit(3)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }

        // Build learning path title
        String title = "Learning Path for " + req.getTechnologyId();
        LearningPath lp = LearningPath.builder()
                .userId(userId)
                .technologyId(req.getTechnologyId())
                .title(title)
                .generatedByAi(true)
                .createdAt(LocalDateTime.now())
                .build();
        lp = pathRepo.save(lp);

        List<LearningPathItem> items = new ArrayList<>();
        int seq = 1;
        for (Long skillId : weakSkillIds) {
            Skill sk = skillRepo.findById(skillId).orElse(null);
            String topic = sk == null ? "Skill " + skillId : sk.getName();
            BigDecimal score = BigDecimal.valueOf(skillScoreMap.getOrDefault(skillId, 0.0));
            LearningPathItem item = LearningPathItem.builder()
                    .learningPath(lp)
                    .skillId(skillId)
                    .topic(topic)
                    .sequenceNo(seq++)
                    .status("PENDING")
                    .score(score)
                    .build();
            items.add(itemRepo.save(item));
        }

        List<LearningPathItemDto> itemDtos = items.stream().map(i -> new LearningPathItemDto(i.getId(), i.getSkillId(), i.getTopic(), i.getSequenceNo(), i.getStatus(), i.getScore())).collect(Collectors.toList());
        LearningPathDto dto = new LearningPathDto(lp.getId(), lp.getUserId(), lp.getTechnologyId(), lp.getTitle(), lp.isGeneratedByAi(), lp.getCreatedAt(), itemDtos);

        return dto;
    }

    public LearningPathDto getCurrentLearningPath(Long userId) {
        // return latest learning path for the user across technologies
        Optional<LearningPath> opt = pathRepo.findAll().stream().filter(p -> Objects.equals(p.getUserId(), userId)).max(Comparator.comparing(LearningPath::getCreatedAt));
        if (opt.isEmpty()) throw new ApiException("No learning path found", HttpStatus.NOT_FOUND);
        return toDto(opt.get());
    }

    public LearningPathDto getById(Long userId, Long id) {
        LearningPath lp = pathRepo.findById(id).orElseThrow(() -> new ApiException("Learning path not found", HttpStatus.NOT_FOUND));
        if (!Objects.equals(lp.getUserId(), userId)) throw new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED);
        return toDto(lp);
    }

    private LearningPathDto toDto(LearningPath lp) {
        List<LearningPathItem> items = itemRepo.findByLearningPath(lp);
        List<LearningPathItemDto> itemDtos = items.stream().map(i -> new LearningPathItemDto(i.getId(), i.getSkillId(), i.getTopic(), i.getSequenceNo(), i.getStatus(), i.getScore())).collect(Collectors.toList());
        return new LearningPathDto(lp.getId(), lp.getUserId(), lp.getTechnologyId(), lp.getTitle(), lp.isGeneratedByAi(), lp.getCreatedAt(), itemDtos);
    }
}
