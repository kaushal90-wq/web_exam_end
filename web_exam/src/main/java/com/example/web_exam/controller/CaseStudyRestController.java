package com.example.web_exam.controller;

import com.example.web_exam.dto.CaseStudyFilterOptions;
import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.service.CaseStudyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public REST API for filtering and reading published portfolio case studies.
 */
@RestController
@Tag(name = "Case Studies (Public)", description = "Filterable portfolio case study endpoints")
public class CaseStudyRestController {

    private final CaseStudyService caseStudyService;

    public CaseStudyRestController(CaseStudyService caseStudyService) {
        this.caseStudyService = caseStudyService;
    }

    @GetMapping("/api/case-studies")
    @Operation(summary = "Filter and list published case studies")
    public CaseStudyPageResponse listPublished(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return caseStudyService.getPublishedCaseStudies(category, industry, tag, year, featured, q, sort, page, size);
    }

    @GetMapping("/api/case-studies/filters")
    @Operation(summary = "Get available filter categories, industries, tags, and years")
    public CaseStudyFilterOptions filterOptions() {
        return caseStudyService.getPublishedFilterOptions();
    }

    @GetMapping("/api/case-studies/{slug}")
    @Operation(summary = "Get a single published case study by slug")
    public CaseStudyResponse getBySlug(@PathVariable String slug) {
        return caseStudyService.getPublishedBySlug(slug);
    }

    @GetMapping("/api/work")
    @Operation(summary = "Filter published case studies (list alias)")
    public List<CaseStudyResponse> listWorkAlias(@RequestParam(required = false) String category) {
        return caseStudyService.getPublishedCaseStudies(category, null, null, null, null, null, "featured", 0, 50)
                .items();
    }

    @GetMapping("/api/work/{slug}")
    @Operation(summary = "Get a published case study by slug (alias)")
    public CaseStudyResponse workDetailAlias(@PathVariable String slug) {
        return caseStudyService.getPublishedBySlug(slug);
    }
}
