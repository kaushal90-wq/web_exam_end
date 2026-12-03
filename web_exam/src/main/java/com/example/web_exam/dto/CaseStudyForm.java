package com.example.web_exam.dto;

import com.example.web_exam.service.CaseStudyService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Thymeleaf form backing object for creating and editing case studies in the CMS Admin UI.
 */
public class CaseStudyForm {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must be at most 150 characters")
    private String title;

    @Size(max = 180, message = "Slug must be at most 180 characters")
    private String slug;

    @NotBlank(message = "Client name is required")
    @Size(max = 120, message = "Client name must be at most 120 characters")
    private String clientName;

    @NotBlank(message = "Industry is required")
    @Size(max = 80, message = "Industry must be at most 80 characters")
    private String industry;

    @NotBlank(message = "Service category is required")
    @Size(max = 80, message = "Service category must be at most 80 characters")
    private String serviceCategory;

    @NotBlank(message = "Summary is required")
    @Size(max = 500, message = "Summary must be at most 500 characters")
    private String summary;

    @NotBlank(message = "Challenge description is required")
    private String challenge;

    @NotBlank(message = "Solution description is required")
    private String solution;

    @NotBlank(message = "Results description is required")
    private String results;

    @Size(max = 80, message = "Impact metric must be at most 80 characters")
    private String impactMetric;

    @NotNull(message = "Project year is required")
    @Min(value = 2000, message = "Project year must be 2000 or later")
    @Max(value = 2100, message = "Project year must be 2100 or earlier")
    private Integer projectYear = 2026;

    @Size(max = 60, message = "Duration must be at most 60 characters")
    private String duration;

    @Size(max = 500, message = "Cover image URL must be at most 500 characters")
    private String coverImageUrl;

    @Size(max = 500, message = "Live URL must be at most 500 characters")
    private String liveUrl;

    @Size(max = 20, message = "Accent color must be at most 20 characters")
    private String accentColor = "#e85d3f";

    private String tagsInput = "";

    private boolean featured = false;

    private boolean published = true;

    private Integer displayOrder = 0;

    public static CaseStudyForm fromResponse(CaseStudyResponse response) {
        CaseStudyForm form = new CaseStudyForm();
        form.setId(response.id());
        form.setTitle(response.title());
        form.setSlug(response.slug());
        form.setClientName(response.clientName());
        form.setIndustry(response.industry());
        form.setServiceCategory(response.serviceCategory());
        form.setSummary(response.summary());
        form.setChallenge(response.challenge());
        form.setSolution(response.solution());
        form.setResults(response.results());
        form.setImpactMetric(response.impactMetric());
        form.setProjectYear(response.projectYear());
        form.setDuration(response.duration());
        form.setCoverImageUrl(response.coverImageUrl());
        form.setLiveUrl(response.liveUrl());
        form.setAccentColor(response.accentColor() != null ? response.accentColor() : "#e85d3f");
        form.setTagsInput(String.join(", ", response.tags()));
        form.setFeatured(response.featured());
        form.setPublished(response.published());
        form.setDisplayOrder(response.displayOrder());
        return form;
    }

    public CaseStudyRequest toRequest() {
        CaseStudyRequest req = new CaseStudyRequest();
        req.setTitle(title);
        req.setSlug(slug);
        req.setClientName(clientName);
        req.setIndustry(industry);
        req.setServiceCategory(serviceCategory);
        req.setSummary(summary);
        req.setChallenge(challenge);
        req.setSolution(solution);
        req.setResults(results);
        req.setImpactMetric(impactMetric);
        req.setProjectYear(projectYear);
        req.setDuration(duration);
        req.setCoverImageUrl(coverImageUrl);
        req.setLiveUrl(liveUrl);
        req.setAccentColor(accentColor);
        req.setTags(CaseStudyService.parseCommaSeparatedTags(tagsInput));
        req.setFeatured(featured);
        req.setPublished(published);
        req.setDisplayOrder(displayOrder);
        return req;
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

    public String getTagsInput() {
        return tagsInput;
    }

    public void setTagsInput(String tagsInput) {
        this.tagsInput = tagsInput;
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
}
