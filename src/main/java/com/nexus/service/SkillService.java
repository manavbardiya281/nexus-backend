package com.nexus.service;

import com.nexus.entity.Skill;
import com.nexus.entity.Technology;
import com.nexus.repository.SkillRepository;
import com.nexus.repository.TechnologyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepo;
    private final TechnologyRepository techRepo;

    public SkillService(SkillRepository skillRepo, TechnologyRepository techRepo) {
        this.skillRepo = skillRepo;
        this.techRepo = techRepo;
    }

    public List<Skill> listByTechnology(Long technologyId) {
        Technology tech = techRepo.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        return skillRepo.findByTechnology(tech);
    }

    public Skill create(Long technologyId, Skill skill) {
        Technology tech = techRepo.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        skill.setTechnology(tech);
        return skillRepo.save(skill);
    }

    public Skill get(Long id) {
        return skillRepo.findById(id).orElseThrow(() -> new RuntimeException("Skill not found"));
    }

    public Skill update(Long id, Skill payload) {
        Skill s = get(id);
        s.setName(payload.getName());
        s.setDifficulty(payload.getDifficulty());
        return skillRepo.save(s);
    }

    public void delete(Long id) {
        skillRepo.deleteById(id);
    }
}
