package com.example.web_exam.dto;

import java.util.List;

/**
 * Paginated and facet-enriched response for filtered case study listings.
 */
public record CaseStudyPageResponse(
        List<CaseStudyResponse> items,
        long totalItems,
        int totalPages,
        int page,
        int size,
        CaseStudyFilterOptions filters
) {
}
