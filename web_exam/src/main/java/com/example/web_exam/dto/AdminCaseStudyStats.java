package com.example.web_exam.dto;

/**
 * Summary counts displayed on the CMS Admin Case Study management dashboard.
 */
public record AdminCaseStudyStats(
        long totalCount,
        long publishedCount,
        long draftCount,
        long featuredCount
) {
}
