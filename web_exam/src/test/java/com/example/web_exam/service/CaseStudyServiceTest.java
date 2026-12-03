package com.example.web_exam.service;

import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyRequest;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.exception.CaseStudyNotFoundException;
import com.example.web_exam.exception.DuplicateSlugException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class CaseStudyServiceTest {

    @Autowired
    private CaseStudyService caseStudyService;

    @Test
    void filtersPublishedByCategoryIndustryTagYearFeaturedAndQuery() {
        CaseStudyPageResponse allPublished = caseStudyService.getPublishedCaseStudies(
                null, null, null, null, null, null, "featured", 0, 20
        );
        assertEquals(6, allPublished.totalItems());
        assertFalse(allPublished.filters().categories().isEmpty());
        assertFalse(allPublished.filters().industries().isEmpty());
        assertFalse(allPublished.filters().tags().isEmpty());

        CaseStudyPageResponse byCategoryAndTag = caseStudyService.getPublishedCaseStudies(
                "Web Engineering", null, "TypeScript", null, null, null, "newest", 0, 20
        );
        assertEquals(1, byCategoryAndTag.totalItems());
        assertEquals("metricflow-revenue-workspace", byCategoryAndTag.items().getFirst().slug());

        CaseStudyPageResponse byIndustryAndFeatured = caseStudyService.getPublishedCaseStudies(
                null, "FinTech", null, 2026, true, "KuberPay", "featured", 0, 20
        );
        assertEquals(1, byIndustryAndFeatured.totalItems());
        assertEquals("kuberpay-checkout-redesign", byIndustryAndFeatured.items().getFirst().slug());
    }

    @Test
    void slugAutoGenerationAndCollisionHandling() {
        CaseStudyRequest first = buildValidRequest("Cloud Native Checkout", null, true);
        CaseStudyResponse createdFirst = caseStudyService.create(first);
        assertEquals("cloud-native-checkout", createdFirst.slug());

        CaseStudyRequest second = buildValidRequest("Cloud Native Checkout", null, true);
        CaseStudyResponse createdSecond = caseStudyService.create(second);
        assertEquals("cloud-native-checkout-2", createdSecond.slug());

        CaseStudyRequest duplicateExplicit = buildValidRequest("Another Title", "cloud-native-checkout", true);
        assertThrows(DuplicateSlugException.class, () -> caseStudyService.create(duplicateExplicit));
    }

    @Test
    void draftCaseStudyHiddenFromPublicButVisibleInAdmin() {
        CaseStudyRequest draftReq = buildValidRequest("Internal Draft Study", "internal-draft-study", false);
        CaseStudyResponse draft = caseStudyService.create(draftReq);

        assertFalse(draft.published());
        assertThrows(CaseStudyNotFoundException.class,
                () -> caseStudyService.getPublishedBySlug("internal-draft-study"));

        CaseStudyPageResponse adminDrafts = caseStudyService.getAdminCaseStudies(
                null, null, null, null, null, false, "Internal Draft", "newest", 0, 20
        );
        assertTrue(adminDrafts.items().stream().anyMatch(item -> item.id().equals(draft.id())));
    }

    @Test
    void updateToggleAndDeleteLifecycle() {
        CaseStudyResponse created = caseStudyService.create(
                buildValidRequest("Lifecycle Test Project", "lifecycle-test-project", false)
        );
        assertNotNull(created.id());

        CaseStudyRequest updateReq = buildValidRequest("Lifecycle Updated Project", "lifecycle-test-project", true);
        updateReq.setImpactMetric("+65% Speed");
        CaseStudyResponse updated = caseStudyService.update(created.id(), updateReq);
        assertEquals("Lifecycle Updated Project", updated.title());
        assertEquals("+65% Speed", updated.impactMetric());
        assertTrue(updated.published());

        CaseStudyResponse featured = caseStudyService.updateFeaturedStatus(created.id(), true);
        assertTrue(featured.featured());

        CaseStudyResponse unpublished = caseStudyService.updatePublishedStatus(created.id(), false);
        assertFalse(unpublished.published());

        caseStudyService.delete(created.id());
        assertThrows(CaseStudyNotFoundException.class, () -> caseStudyService.getById(created.id()));
    }

    private CaseStudyRequest buildValidRequest(String title, String slug, boolean published) {
        CaseStudyRequest req = new CaseStudyRequest();
        req.setTitle(title);
        req.setSlug(slug);
        req.setClientName("Test Client Inc");
        req.setIndustry("SaaS");
        req.setServiceCategory("Web Engineering");
        req.setSummary("Concise test summary for case study verification.");
        req.setChallenge("Legacy monolith bottlenecks.");
        req.setSolution("Modular Spring Boot service with JPA specifications.");
        req.setResults("Reduced p95 latency by 55%.");
        req.setImpactMetric("+55% Faster");
        req.setProjectYear(2026);
        req.setDuration("6 weeks");
        req.setTags(Set.of("Spring Boot", "MySQL"));
        req.setFeatured(false);
        req.setPublished(published);
        req.setDisplayOrder(10);
        return req;
    }
}
