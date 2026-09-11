package com.nexus.service;

import com.nexus.entity.Technology;
import com.nexus.repository.TechnologyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TechnologyService {

    private final TechnologyRepository repo;

    public TechnologyService(TechnologyRepository repo) {
        this.repo = repo;
    }

    public List<Technology> listAll() {
        return repo.findAll();
    }

    public Technology get(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Technology not found"));
    }

    public Technology create(Technology t) {
        return repo.save(t);
    }

    public Technology update(Long id, Technology t) {
        Technology ex = get(id);
        ex.setName(t.getName());
        ex.setDescription(t.getDescription());
        return repo.save(ex);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
