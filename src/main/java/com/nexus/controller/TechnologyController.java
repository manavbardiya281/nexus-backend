package com.nexus.controller;

import com.nexus.common.response.ApiResponse;
import com.nexus.entity.Technology;
import com.nexus.service.TechnologyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/technologies")
public class TechnologyController {

    private final TechnologyService techService;

    public TechnologyController(TechnologyService techService) {
        this.techService = techService;
    }

    @GetMapping
    public ApiResponse<List<Technology>> list() {
        return ApiResponse.ok(techService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Technology> get(@PathVariable Long id) {
        return ApiResponse.ok(techService.get(id));
    }

    @PostMapping
    public ApiResponse<Technology> create(@RequestBody Technology t) {
        return ApiResponse.ok("Created", techService.create(t));
    }

    @PutMapping("/{id}")
    public ApiResponse<Technology> update(@PathVariable Long id, @RequestBody Technology t) {
        return ApiResponse.ok("Updated", techService.update(id, t));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        techService.delete(id);
        return ApiResponse.ok("Deleted", null);
    }
}
