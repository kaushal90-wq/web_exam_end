package com.example.web_exam.dto;

import java.util.List;

/**
 * Available facet values for filtering case studies on /work and /api/case-studies.
 */
public record CaseStudyFilterOptions(
        List<String> categories,
        List<String> industries,
        List<String> tags,
        List<Integer> years
) {
}
