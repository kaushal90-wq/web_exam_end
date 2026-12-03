package com.example.web_exam.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CaseStudyWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicWorkPageRendersPublishedStudiesAndFilters() throws Exception {
        mockMvc.perform(get("/work"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KuberPay Merchant Checkout Redesign")))
                .andExpect(content().string(not(containsString("NovaBank Open Banking Developer Portal"))));

        mockMvc.perform(get("/work")
                        .param("category", "Web Engineering")
                        .param("tag", "TypeScript"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MetricFlow Revenue Analytics Workspace")))
                .andExpect(content().string(not(containsString("KuberPay Merchant Checkout Redesign"))));
    }

    @Test
    void publicWorkSlugDetailAndNotFound() throws Exception {
        mockMvc.perform(get("/work/kuberpay-checkout-redesign"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KuberPay Merchant Checkout Redesign")))
                .andExpect(content().string(containsString("The Challenge")));

        // Draft should not be publicly accessible
        mockMvc.perform(get("/work/novabank-open-banking-portal"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/work/non-existent-case-study"))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicApiFiltersAndFacets() throws Exception {
        mockMvc.perform(get("/api/case-studies")
                        .param("industry", "FinTech")
                        .param("featured", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].slug").value("kuberpay-checkout-redesign"))
                .andExpect(jsonPath("$.filters.categories", hasItem("Web Engineering")));

        mockMvc.perform(get("/api/case-studies/filters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.industries", hasItem("FinTech")))
                .andExpect(jsonPath("$.tags", hasItem("Spring Boot")));
    }

    @Test
    void adminRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/admin/case-studies"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/api/admin/case-studies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminRestCrudAndValidation() throws Exception {
        // Validation error check
        mockMvc.perform(post("/api/admin/case-studies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "clientName": "Acme"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.industry").exists());

        // Create valid case study
        MvcResult createResult = mockMvc.perform(post("/api/admin/case-studies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "AstraCloud Edge Observability",
                                  "clientName": "AstraCloud",
                                  "industry": "SaaS",
                                  "serviceCategory": "Performance & Cloud",
                                  "summary": "Real-time trace filtering and alerting dashboard for distributed microservices.",
                                  "challenge": "Engineers lacked sub-second query filtering across regional telemetry.",
                                  "solution": "Built indexed query pipelines and keyboard-accessible filter views.",
                                  "results": "Mean time to resolution dropped by 48%.",
                                  "impactMetric": "-48% MTTR",
                                  "projectYear": 2026,
                                  "duration": "7 weeks",
                                  "tags": ["Spring Boot", "Redis"],
                                  "featured": true,
                                  "published": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("astracloud-edge-observability"))
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        String idStr = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        // Verify newly created case study is live on /work/{slug}
        mockMvc.perform(get("/work/astracloud-edge-observability"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("AstraCloud Edge Observability")));

        // Update via PUT
        mockMvc.perform(put("/api/admin/case-studies/" + idStr)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "AstraCloud Edge Observability v2",
                                  "slug": "astracloud-edge-observability",
                                  "clientName": "AstraCloud",
                                  "industry": "SaaS",
                                  "serviceCategory": "Performance & Cloud",
                                  "summary": "Updated summary for AstraCloud platform.",
                                  "challenge": "Engineers lacked sub-second query filtering.",
                                  "solution": "Built indexed query pipelines.",
                                  "results": "MTTR dropped by 52%.",
                                  "impactMetric": "-52% MTTR",
                                  "projectYear": 2026,
                                  "tags": ["Spring Boot", "Docker"],
                                  "featured": false,
                                  "published": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("AstraCloud Edge Observability v2"))
                .andExpect(jsonPath("$.impactMetric").value("-52% MTTR"));

        // Unpublish via PATCH -> hidden from public slug
        mockMvc.perform(patch("/api/admin/case-studies/" + idStr + "/publish")
                        .param("published", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.published").value(false));

        mockMvc.perform(get("/work/astracloud-edge-observability"))
                .andExpect(status().isNotFound());

        // Feature toggle via PATCH
        mockMvc.perform(patch("/api/admin/case-studies/" + idStr + "/feature")
                        .param("featured", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.featured").value(true));

        // Delete via DELETE
        mockMvc.perform(delete("/api/admin/case-studies/" + idStr))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminMvcDashboardAndFormSubmission() throws Exception {
        mockMvc.perform(get("/admin/case-studies"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Case Study Management")))
                .andExpect(content().string(containsString("NovaBank Open Banking Developer Portal")));

        mockMvc.perform(post("/admin/case-studies")
                        .with(csrf())
                        .param("title", "Studio Portal Refresh")
                        .param("clientName", "FinEdge")
                        .param("industry", "FinTech")
                        .param("serviceCategory", "Web Engineering")
                        .param("summary", "Re-engineered investor portal with clean typography.")
                        .param("challenge", "Slow legacy pages.")
                        .param("solution", "Modern Spring MVC + Thymeleaf templates.")
                        .param("results", "Page speed score reached 98.")
                        .param("projectYear", "2026")
                        .param("tagsInput", "Spring Boot, Thymeleaf")
                        .param("published", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/case-studies"));

        mockMvc.perform(get("/api/admin/case-studies/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount", greaterThanOrEqualTo(8)));
    }
}
