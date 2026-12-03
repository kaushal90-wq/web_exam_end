package com.example.web_exam.service;

import com.example.web_exam.entity.CaseStudy;
import com.example.web_exam.repository.CaseStudyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@org.springframework.stereotype.Service
public class CaseStudyService {
    private final CaseStudyRepository repo;
    public CaseStudyService(CaseStudyRepository repo) { this.repo = repo; }
    public List<CaseStudy> all() { return repo.findAll(); }
    public CaseStudy create(CaseStudy item) { item.setId(null); return repo.save(item); }
    public CaseStudy update(Long id, CaseStudy item) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        item.setId(id); return repo.save(item);
    }
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        repo.deleteById(id);
    }
    public List<CaseStudy> filter(String category) { return category == null || category.isBlank() ? all() : repo.findByCategoryIgnoreCase(category); }
    public CaseStudy bySlug(String slug) { return repo.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
}
