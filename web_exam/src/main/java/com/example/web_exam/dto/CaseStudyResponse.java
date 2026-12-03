package com.example.web_exam.dto;

import com.example.web_exam.model.CaseStudy;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * API response DTO representing a portfolio case study.
 */
public record CaseStudyResponse(
        Long id,
        String title,
        String slug,
        String clientName,
        String industry,
        String serviceCategory,
        String summary,
        String challenge,
        String solution,
        String results,
        String impactMetric,
        Integer projectYear,
        String duration,
        String coverImageUrl,
        String liveUrl,
        String accentColor,
        Set<String> tags,
        boolean featured,
        boolean published,
        Integer displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CaseStudyResponse fromEntity(CaseStudy entity) {
        return new CaseStudyResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getSlug(),
                entity.getClientName(),
                entity.getIndustry(),
                entity.getServiceCategory(),
                entity.getSummary(),
                entity.getChallenge(),
                entity.getSolution(),
                entity.getResults(),
                entity.getImpactMetric(),
                entity.getProjectYear(),
                entity.getDuration(),
                entity.getCoverImageUrl(),
                entity.getLiveUrl(),
                entity.getAccentColor(),
                new LinkedHashSet<>(entity.getTags()),
                entity.isFeatured(),
                entity.isPublished(),
                entity.getDisplayOrder(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
