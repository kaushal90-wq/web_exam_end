package com.example.web_exam.service;

import com.example.web_exam.dto.AdminCaseStudyStats;
import com.example.web_exam.dto.CaseStudyFilterOptions;
import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyRequest;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.exception.CaseStudyNotFoundException;
import com.example.web_exam.exception.DuplicateSlugException;
import com.example.web_exam.model.CaseStudy;
import com.example.web_exam.repository.CaseStudyRepository;
import com.example.web_exam.repository.CaseStudySpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Business logic for filtering, reading, and managing portfolio case studies.
 */
@Service
public class CaseStudyService {

    private static final int DEFAULT_PAGE_SIZE = 12;
    private static final int MAX_PAGE_SIZE = 50;
    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s_]+");
    private static final Pattern MULTIPLE_HYPHENS = Pattern.compile("-{2,}");

    private final CaseStudyRepository repository;

    public CaseStudyService(CaseStudyRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CaseStudyPageResponse getPublishedCaseStudies(
            String category,
            String industry,
            String tag,
            Integer year,
            Boolean featured,
            String q,
            String sort,
            int page,
            int size
    ) {
        return queryCaseStudies(true, category, industry, tag, year, featured, q, sort, page, size);
    }

    @Transactional(readOnly = true)
    public CaseStudyPageResponse getAdminCaseStudies(
            String category,
            String industry,
            String tag,
            Integer year,
            Boolean featured,
            Boolean published,
            String q,
            String sort,
            int page,
            int size
    ) {
        return queryCaseStudies(published, category, industry, tag, year, featured, q, sort, page, size);
    }

    private CaseStudyPageResponse queryCaseStudies(
            Boolean publishedFilter,
            String category,
            String industry,
            String tag,
            Integer year,
            Boolean featured,
            String q,
            String sort,
            int page,
            int size
    ) {
        int safePage = Math.max(0, page);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, resolveSort(sort));

        Specification<CaseStudy> spec = CaseStudySpecifications.withFilters(
                publishedFilter, category, industry, tag, year, featured, q
        );
        Page<CaseStudy> result = repository.findAll(spec, pageable);

        List<CaseStudyResponse> items = result.getContent().stream()
                .map(CaseStudyResponse::fromEntity)
                .toList();

        return new CaseStudyPageResponse(
                items,
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize(),
                getPublishedFilterOptions()
        );
    }

    @Transactional(readOnly = true)
    public CaseStudyResponse getPublishedBySlug(String slug) {
        CaseStudy study = repository.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> new CaseStudyNotFoundException("No published case study found for slug: " + slug));
        return CaseStudyResponse.fromEntity(study);
    }

    @Transactional(readOnly = true)
    public CaseStudyResponse getById(Long id) {
        CaseStudy study = repository.findById(id)
                .orElseThrow(() -> new CaseStudyNotFoundException("Case study not found with id: " + id));
        return CaseStudyResponse.fromEntity(study);
    }

    @Transactional(readOnly = true)
    public List<CaseStudyResponse> getRelatedPublishedCaseStudies(CaseStudyResponse current) {
        List<CaseStudy> related = repository
                .findTop3ByPublishedTrueAndServiceCategoryAndIdNotOrderByFeaturedDescDisplayOrderAscCreatedAtDesc(
                        current.serviceCategory(), current.id()
                );
        if (related.size() < 3) {
            List<CaseStudy> fallback = repository
                    .findTop3ByPublishedTrueAndIdNotOrderByFeaturedDescDisplayOrderAscCreatedAtDesc(current.id());
            Set<Long> seenIds = new LinkedHashSet<>();
            related.forEach(c -> seenIds.add(c.getId()));
            List<CaseStudy> combined = new java.util.ArrayList<>(related);
            for (CaseStudy candidate : fallback) {
                if (combined.size() >= 3) {
                    break;
                }
                if (seenIds.add(candidate.getId())) {
                    combined.add(candidate);
                }
            }
            related = combined;
        }
        return related.stream().map(CaseStudyResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public CaseStudyFilterOptions getPublishedFilterOptions() {
        return new CaseStudyFilterOptions(
                repository.findDistinctPublishedServiceCategories(),
                repository.findDistinctPublishedIndustries(),
                repository.findDistinctPublishedTags(),
                repository.findDistinctPublishedYears()
        );
    }

    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return repository.findAllDistinctServiceCategories();
    }

    @Transactional(readOnly = true)
    public AdminCaseStudyStats getAdminStats() {
        long total = repository.count();
        long published = repository.countByPublishedTrue();
        long drafts = repository.countByPublishedFalse();
        long featured = repository.countByFeaturedTrue();
        return new AdminCaseStudyStats(total, published, drafts, featured);
    }

    @Transactional
    public CaseStudyResponse create(CaseStudyRequest request) {
        CaseStudy entity = new CaseStudy();
        applyRequest(entity, request, null);
        CaseStudy saved = repository.save(entity);
        return CaseStudyResponse.fromEntity(saved);
    }

    @Transactional
    public CaseStudyResponse update(Long id, CaseStudyRequest request) {
        CaseStudy entity = repository.findById(id)
                .orElseThrow(() -> new CaseStudyNotFoundException("Case study not found with id: " + id));
        applyRequest(entity, request, id);
        CaseStudy saved = repository.save(entity);
        return CaseStudyResponse.fromEntity(saved);
    }

    @Transactional
    public CaseStudyResponse updatePublishedStatus(Long id, boolean published) {
        CaseStudy entity = repository.findById(id)
                .orElseThrow(() -> new CaseStudyNotFoundException("Case study not found with id: " + id));
        entity.setPublished(published);
        return CaseStudyResponse.fromEntity(repository.save(entity));
    }

    @Transactional
    public CaseStudyResponse updateFeaturedStatus(Long id, boolean featured) {
        CaseStudy entity = repository.findById(id)
                .orElseThrow(() -> new CaseStudyNotFoundException("Case study not found with id: " + id));
        entity.setFeatured(featured);
        return CaseStudyResponse.fromEntity(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CaseStudyNotFoundException("Case study not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private void applyRequest(CaseStudy entity, CaseStudyRequest request, Long existingId) {
        entity.setTitle(request.getTitle().trim());
        entity.setClientName(request.getClientName().trim());
        entity.setIndustry(request.getIndustry().trim());
        entity.setServiceCategory(request.getServiceCategory().trim());
        entity.setSummary(request.getSummary().trim());
        entity.setChallenge(request.getChallenge().trim());
        entity.setSolution(request.getSolution().trim());
        entity.setResults(request.getResults().trim());
        entity.setImpactMetric(trimToNull(request.getImpactMetric()));
        entity.setProjectYear(request.getProjectYear());
        entity.setDuration(trimToNull(request.getDuration()));
        entity.setCoverImageUrl(trimToNull(request.getCoverImageUrl()));
        entity.setLiveUrl(trimToNull(request.getLiveUrl()));
        entity.setAccentColor(trimToNull(request.getAccentColor()) != null ? request.getAccentColor().trim() : "#e85d3f");
        entity.setTags(normalizeTags(request.getTags()));
        entity.setFeatured(request.isFeatured());
        entity.setPublished(request.isPublished());
        entity.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);

        String resolvedSlug = resolveUniqueSlug(request.getSlug(), request.getTitle(), existingId);
        entity.setSlug(resolvedSlug);
    }

    private String resolveUniqueSlug(String requestedSlug, String title, Long existingId) {
        boolean explicitSlugProvided = requestedSlug != null && !requestedSlug.isBlank();
        String baseSlug = slugify(explicitSlugProvided ? requestedSlug : title);
        if (baseSlug.isEmpty()) {
            baseSlug = "case-study";
        }

        if (explicitSlugProvided) {
            boolean conflict = existingId == null
                    ? repository.existsBySlug(baseSlug)
                    : repository.existsBySlugAndIdNot(baseSlug, existingId);
            if (conflict) {
                throw new DuplicateSlugException("A case study with slug '" + baseSlug + "' already exists.");
            }
            return baseSlug;
        }

        String candidate = baseSlug;
        int suffix = 2;
        while (existingId == null
                ? repository.existsBySlug(candidate)
                : repository.existsBySlugAndIdNot(candidate, existingId)) {
            candidate = baseSlug + "-" + suffix++;
        }
        return candidate;
    }

    public static String slugify(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String hyphenated = WHITESPACE.matcher(normalized.trim()).replaceAll("-");
        String cleaned = NON_LATIN.matcher(hyphenated).replaceAll("").toLowerCase(Locale.ROOT);
        cleaned = MULTIPLE_HYPHENS.matcher(cleaned).replaceAll("-");
        return cleaned.replaceAll("^-+|-+$", "");
    }

    public static Set<String> normalizeTags(Set<String> rawTags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (rawTags == null) {
            return normalized;
        }
        for (String raw : rawTags) {
            if (raw != null) {
                String trimmed = raw.trim();
                if (!trimmed.isEmpty()) {
                    normalized.add(trimmed);
                }
            }
        }
        return normalized;
    }

    public static Set<String> parseCommaSeparatedTags(String raw) {
        Set<String> tags = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) {
            return tags;
        }
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                tags.add(trimmed);
            }
        }
        return tags;
    }

    private Sort resolveSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(
                    Sort.Order.desc("featured"),
                    Sort.Order.asc("displayOrder"),
                    Sort.Order.desc("projectYear"),
                    Sort.Order.desc("createdAt")
            );
        }
        return switch (sort.trim().toLowerCase(Locale.ROOT)) {
            case "newest" -> Sort.by(
                    Sort.Order.desc("projectYear"),
                    Sort.Order.desc("createdAt"),
                    Sort.Order.asc("displayOrder")
            );
            case "oldest" -> Sort.by(
                    Sort.Order.asc("projectYear"),
                    Sort.Order.asc("createdAt")
            );
            case "title" -> Sort.by(Sort.Order.asc("title"));
            default -> Sort.by(
                    Sort.Order.desc("featured"),
                    Sort.Order.asc("displayOrder"),
                    Sort.Order.desc("projectYear"),
                    Sort.Order.desc("createdAt")
            );
        };
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
