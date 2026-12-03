package com.example.web_exam.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Portfolio case study entity managed by CMS admins and displayed on /work and /work/{slug}.
 */
@Entity
@Table(name = "case_studies")
public class CaseStudy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must be at most 150 characters")
    @Column(nullable = false, length = 150)
    private String title;

    @Size(max = 180, message = "Slug must be at most 180 characters")
    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @NotBlank(message = "Client name is required")
    @Size(max = 120, message = "Client name must be at most 120 characters")
    @Column(name = "client_name", nullable = false, length = 120)
    private String clientName;

    @NotBlank(message = "Industry is required")
    @Size(max = 80, message = "Industry must be at most 80 characters")
    @Column(nullable = false, length = 80)
    private String industry;

    @NotBlank(message = "Service category is required")
    @Size(max = 80, message = "Service category must be at most 80 characters")
    @Column(name = "service_category", nullable = false, length = 80)
    private String serviceCategory;

    @NotBlank(message = "Summary is required")
    @Size(max = 500, message = "Summary must be at most 500 characters")
    @Column(nullable = false, length = 500)
    private String summary;

    @NotBlank(message = "Challenge description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String challenge;

    @NotBlank(message = "Solution description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String solution;

    @NotBlank(message = "Results description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String results;

    @Size(max = 80, message = "Impact metric must be at most 80 characters")
    @Column(name = "impact_metric", length = 80)
    private String impactMetric;

    @NotNull(message = "Project year is required")
    @Min(value = 2000, message = "Project year must be 2000 or later")
    @Max(value = 2100, message = "Project year must be 2100 or earlier")
    @Column(name = "project_year", nullable = false)
    private Integer projectYear = 2026;

    @Size(max = 60, message = "Duration must be at most 60 characters")
    @Column(length = 60)
    private String duration;

    @Size(max = 500, message = "Cover image URL must be at most 500 characters")
    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Size(max = 500, message = "Live URL must be at most 500 characters")
    @Column(name = "live_url", length = 500)
    private String liveUrl;

    @Size(max = 20, message = "Accent color must be at most 20 characters")
    @Column(name = "accent_color", length = 20)
    private String accentColor = "#e85d3f";

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "case_study_tags", joinColumns = @JoinColumn(name = "case_study_id"))
    @Column(name = "tag", length = 60)
    private Set<String> tags = new LinkedHashSet<>();

    @Column(nullable = false)
    private boolean featured = false;

    @Column(nullable = false)
    private boolean published = true;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public CaseStudy() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.displayOrder == null) {
            this.displayOrder = 0;
        }
        if (this.accentColor == null || this.accentColor.isBlank()) {
            this.accentColor = "#e85d3f";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.displayOrder == null) {
            this.displayOrder = 0;
        }
        if (this.accentColor == null || this.accentColor.isBlank()) {
            this.accentColor = "#e85d3f";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getChallenge() {
        return challenge;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getResults() {
        return results;
    }

    public void setResults(String results) {
        this.results = results;
    }

    public String getImpactMetric() {
        return impactMetric;
    }

    public void setImpactMetric(String impactMetric) {
        this.impactMetric = impactMetric;
    }

    public Integer getProjectYear() {
        return projectYear;
    }

    public void setProjectYear(Integer projectYear) {
        this.projectYear = projectYear;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getLiveUrl() {
        return liveUrl;
    }

    public void setLiveUrl(String liveUrl) {
        this.liveUrl = liveUrl;
    }

    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags != null ? new LinkedHashSet<>(tags) : new LinkedHashSet<>();
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
