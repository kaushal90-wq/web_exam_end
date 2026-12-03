package com.example.web_exam.controller;

import com.example.web_exam.entity.CaseStudy;
import com.example.web_exam.service.CaseStudyService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
public class CaseStudyController {
    private final CaseStudyService service;
    public CaseStudyController(CaseStudyService service) { this.service = service; }
    @GetMapping("/api/work") public List<CaseStudy> all(@RequestParam(required=false) String category) { return service.filter(category); }
    @GetMapping("/api/work/{slug}") public CaseStudy detail(@PathVariable String slug) { return service.bySlug(slug); }
    @PostMapping("/api/admin/case-studies") @ResponseStatus(HttpStatus.CREATED)
    public CaseStudy create(@Valid @RequestBody CaseStudy item) { return service.create(item); }
    @PutMapping("/api/admin/case-studies/{id}")
    public CaseStudy update(@PathVariable Long id, @Valid @RequestBody CaseStudy item) { return service.update(id,item); }
    @DeleteMapping("/api/admin/case-studies/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
