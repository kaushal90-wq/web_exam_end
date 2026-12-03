package com.example.web_exam.controller;

import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.service.CaseStudyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Public Spring MVC controller serving the filterable /work portfolio and /work/{slug} detail pages.
 */
@Controller
@RequestMapping("/work")
public class WorkController {

    private final CaseStudyService caseStudyService;

    public WorkController(CaseStudyService caseStudyService) {
        this.caseStudyService = caseStudyService;
    }

    @GetMapping
    public String listWork(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model
    ) {
        CaseStudyPageResponse pageResponse = caseStudyService.getPublishedCaseStudies(
                category, industry, tag, year, featured, q, sort, page, size
        );

        boolean hasActiveFilters = hasText(category)
                || hasText(industry)
                || hasText(tag)
                || year != null
                || Boolean.TRUE.equals(featured)
                || hasText(q);

        model.addAttribute("pageResponse", pageResponse);
        model.addAttribute("studies", pageResponse.items());
        model.addAttribute("filters", pageResponse.filters());
        model.addAttribute("activeCategory", category != null ? category : "");
        model.addAttribute("activeIndustry", industry != null ? industry : "");
        model.addAttribute("activeTag", tag != null ? tag : "");
        model.addAttribute("activeYear", year);
        model.addAttribute("activeFeatured", Boolean.TRUE.equals(featured));
        model.addAttribute("activeQuery", q != null ? q : "");
        model.addAttribute("activeSort", sort);
        model.addAttribute("hasActiveFilters", hasActiveFilters);
        model.addAttribute("activePage", "work");

        return "work/index";
    }

    @GetMapping("/{slug}")
    public String caseStudyDetail(@PathVariable String slug, Model model) {
        CaseStudyResponse study = caseStudyService.getPublishedBySlug(slug);
        model.addAttribute("study", study);
        model.addAttribute("relatedStudies", caseStudyService.getRelatedPublishedCaseStudies(study));
        model.addAttribute("activePage", "work");
        return "work/detail";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
