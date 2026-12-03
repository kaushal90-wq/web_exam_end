package com.example.web_exam.controller;

import com.example.web_exam.dto.AdminCaseStudyStats;
import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyRequest;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.service.CaseStudyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * CMS Admin REST API for creating, updating, publishing, and deleting case studies.
 */
@RestController
@RequestMapping("/api/admin/case-studies")
@Tag(name = "Case Studies (Admin)", description = "Protected CMS endpoints for managing case studies")
public class AdminCaseStudyRestController {

    private final CaseStudyService caseStudyService;

    public AdminCaseStudyRestController(CaseStudyService caseStudyService) {
        this.caseStudyService = caseStudyService;
    }

    @GetMapping
    @Operation(summary = "List and filter all case studies (including drafts)")
    public CaseStudyPageResponse listAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean published,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return caseStudyService.getAdminCaseStudies(category, industry, tag, year, featured, published, q, sort, page, size);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get CMS summary statistics for case studies")
    public AdminCaseStudyStats stats() {
        return caseStudyService.getAdminStats();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get any case study by ID")
    public CaseStudyResponse getById(@PathVariable Long id) {
        return caseStudyService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create a new case study")
    public ResponseEntity<CaseStudyResponse> create(@Valid @RequestBody CaseStudyRequest request) {
        CaseStudyResponse created = caseStudyService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing case study")
    public ResponseEntity<CaseStudyResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CaseStudyRequest request
    ) {
        return ResponseEntity.ok(caseStudyService.update(id, request));
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Set or toggle the published status of a case study")
    public ResponseEntity<CaseStudyResponse> updatePublished(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean published
    ) {
        boolean targetState = published != null ? published : !caseStudyService.getById(id).published();
        return ResponseEntity.ok(caseStudyService.updatePublishedStatus(id, targetState));
    }

    @PatchMapping("/{id}/feature")
    @Operation(summary = "Set or toggle the featured status of a case study")
    public ResponseEntity<CaseStudyResponse> updateFeatured(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean featured
    ) {
        boolean targetState = featured != null ? featured : !caseStudyService.getById(id).featured();
        return ResponseEntity.ok(caseStudyService.updateFeaturedStatus(id, targetState));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a case study by ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        caseStudyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
