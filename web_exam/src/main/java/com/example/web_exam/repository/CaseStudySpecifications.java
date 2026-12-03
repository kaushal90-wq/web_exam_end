package com.example.web_exam.repository;

import com.example.web_exam.model.CaseStudy;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic JPA Specifications for multi-criteria filtering of portfolio case studies.
 */
public final class CaseStudySpecifications {

    private CaseStudySpecifications() {
    }

    public static Specification<CaseStudy> withFilters(
            Boolean publishedOnly,
            String category,
            String industry,
            String tag,
            Integer year,
            Boolean featured,
            String queryText
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (publishedOnly != null) {
                predicates.add(cb.equal(root.get("published"), publishedOnly));
            }

            if (hasText(category)) {
                predicates.add(cb.equal(cb.lower(root.get("serviceCategory")), category.trim().toLowerCase()));
            }

            if (hasText(industry)) {
                predicates.add(cb.equal(cb.lower(root.get("industry")), industry.trim().toLowerCase()));
            }

            if (year != null) {
                predicates.add(cb.equal(root.get("projectYear"), year));
            }

            if (featured != null) {
                predicates.add(cb.equal(root.get("featured"), featured));
            }

            if (hasText(tag)) {
                if (query != null) {
                    query.distinct(true);
                }
                Join<CaseStudy, String> tagJoin = root.join("tags", JoinType.INNER);
                predicates.add(cb.equal(cb.lower(tagJoin), tag.trim().toLowerCase()));
            }

            if (hasText(queryText)) {
                if (query != null) {
                    query.distinct(true);
                }
                String pattern = "%" + queryText.trim().toLowerCase() + "%";
                Join<CaseStudy, String> tagSearchJoin = root.join("tags", JoinType.LEFT);
                Predicate textMatch = cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("clientName")), pattern),
                        cb.like(cb.lower(root.get("industry")), pattern),
                        cb.like(cb.lower(root.get("serviceCategory")), pattern),
                        cb.like(cb.lower(root.get("summary")), pattern),
                        cb.like(cb.lower(root.get("impactMetric")), pattern),
                        cb.like(cb.lower(tagSearchJoin), pattern)
                );
                predicates.add(textMatch);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
