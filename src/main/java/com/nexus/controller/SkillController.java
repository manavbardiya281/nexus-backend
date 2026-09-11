package com.nexus.controller;

import com.nexus.common.response.ApiResponse;
import com.nexus.entity.Skill;
import com.nexus.service.SkillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping("/by-technology/{technologyId}")
    public ApiResponse<List<Skill>> listByTechnology(@PathVariable Long technologyId) {
        return ApiResponse.ok(skillService.listByTechnology(technologyId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Skill> get(@PathVariable Long id) {
        return ApiResponse.ok(skillService.get(id));
    }

    @PostMapping("/technology/{technologyId}")
    public ApiResponse<Skill> create(@PathVariable Long technologyId, @RequestBody Skill skill) {
        return ApiResponse.ok("Created", skillService.create(technologyId, skill));
    }

    @PutMapping("/{id}")
    public ApiResponse<Skill> update(@PathVariable Long id, @RequestBody Skill payload) {
        return ApiResponse.ok("Updated", skillService.update(id, payload));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        skillService.delete(id);
        return ApiResponse.ok("Deleted", null);
    }
}
