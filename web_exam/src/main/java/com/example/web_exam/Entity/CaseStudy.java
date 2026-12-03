package com.example.web_exam.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
public class CaseStudy {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=255)
    private String title;
    @NotBlank @Size(max=255) @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") @Column(unique=true, nullable=false)
    private String slug;
    @NotBlank @Size(max=255)
    private String category;
    @NotBlank @Size(max=5000) @Column(length=5000)
    private String description;
    @Size(max=255)
    private String imageUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
