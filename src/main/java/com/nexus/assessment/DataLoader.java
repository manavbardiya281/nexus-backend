package com.nexus.assessment;

import com.nexus.assessment.entity.AssessmentQuestion;
import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import com.nexus.repository.SkillRepository;
import com.nexus.repository.TechnologyRepository;
import com.nexus.assessment.repository.AssessmentQuestionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements ApplicationRunner {

    private final TechnologyRepository techRepo;
    private final SkillRepository skillRepo;
    private final AssessmentQuestionRepository questionRepo;

    public DataLoader(TechnologyRepository techRepo, SkillRepository skillRepo, AssessmentQuestionRepository questionRepo) {
        this.techRepo = techRepo;
        this.skillRepo = skillRepo;
        this.questionRepo = questionRepo;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Seed only if empty
        if (techRepo.count() == 0) {
            Technology spring = Technology.builder().name("Spring Boot").description("Spring Boot framework").build();
            techRepo.save(spring);

            Skill rest = Skill.builder().technology(spring).name("REST API").difficulty("BEGINNER").build();
            Skill jpa = Skill.builder().technology(spring).name("JPA").difficulty("BEGINNER").build();
            Skill security = Skill.builder().technology(spring).name("Spring Security").difficulty("BEGINNER").build();
            skillRepo.saveAll(List.of(rest, jpa, security));

            // Add questions mapped to skills. Options format: A|B|C|D
            AssessmentQuestion q1 = AssessmentQuestion.builder()
                    .technology(spring)
                    .skill(rest)
                    .questionText("What annotation is used to map HTTP GET requests in Spring MVC?")
                    .options("@GetMapping|@PostMapping|@RequestMapping|@Controller")
                    .correctOption("A")
                    .difficulty("EASY")
                    .build();

            AssessmentQuestion q2 = AssessmentQuestion.builder()
                    .technology(spring)
                    .skill(jpa)
                    .questionText("Which annotation marks a JPA entity?")
                    .options("@Entity|@Table|@Repository|@Service")
                    .correctOption("A")
                    .difficulty("EASY")
                    .build();

            AssessmentQuestion q3 = AssessmentQuestion.builder()
                    .technology(spring)
                    .skill(security)
                    .questionText("Which filter is commonly used to process JWT in Spring Security?")
                    .options("JwtAuthenticationFilter|CsrfFilter|CorsFilter|OncePerRequestFilter")
                    .correctOption("A")
                    .difficulty("MEDIUM")
                    .build();

            questionRepo.saveAll(List.of(q1, q2, q3));
        }
    }
}
