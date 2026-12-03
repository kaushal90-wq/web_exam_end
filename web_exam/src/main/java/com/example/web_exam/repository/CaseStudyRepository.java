package com.example.web_exam.repository;

import com.example.web_exam.model.CaseStudy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaseStudyRepository extends JpaRepository<CaseStudy, Long>, JpaSpecificationExecutor<CaseStudy> {

    Optional<CaseStudy> findBySlug(String slug);

    Optional<CaseStudy> findBySlugAndPublishedTrue(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<CaseStudy> findTop3ByPublishedTrueAndServiceCategoryAndIdNotOrderByFeaturedDescDisplayOrderAscCreatedAtDesc(
            String serviceCategory, Long id);

    List<CaseStudy> findTop3ByPublishedTrueAndIdNotOrderByFeaturedDescDisplayOrderAscCreatedAtDesc(Long id);

    @Query("SELECT DISTINCT c.serviceCategory FROM CaseStudy c WHERE c.published = true ORDER BY c.serviceCategory ASC")
    List<String> findDistinctPublishedServiceCategories();

    @Query("SELECT DISTINCT c.industry FROM CaseStudy c WHERE c.published = true ORDER BY c.industry ASC")
    List<String> findDistinctPublishedIndustries();

    @Query("SELECT DISTINCT c.projectYear FROM CaseStudy c WHERE c.published = true ORDER BY c.projectYear DESC")
    List<Integer> findDistinctPublishedYears();

    @Query("SELECT DISTINCT t FROM CaseStudy c JOIN c.tags t WHERE c.published = true ORDER BY t ASC")
    List<String> findDistinctPublishedTags();

    @Query("SELECT DISTINCT c.serviceCategory FROM CaseStudy c ORDER BY c.serviceCategory ASC")
    List<String> findAllDistinctServiceCategories();

    long countByPublishedTrue();

    long countByPublishedFalse();

    long countByFeaturedTrue();
}
