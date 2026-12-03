package com.example.web_exam;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudioEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void allPublicStudioPagesRenderWithDesignTokens() throws Exception {
        for (String route : new String[]{"/", "/services", "/work", "/about", "/contact", "/login"}) {
            mockMvc.perform(get(route))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("/css/tokens.css")))
                    .andExpect(content().string(containsString("Angaar Labs")));
        }

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("KuberPay Merchant Checkout Redesign")));

        mockMvc.perform(get("/services"))
                .andExpect(content().string(containsString("Web Engineering")))
                .andExpect(content().string(containsString("UI/UX &amp; Design Systems")));
    }

    @Test
    void ps15DemoChecklistInquirySubmissionAndAdminVisibility() throws Exception {
        // 1. Validation rejects invalid email on /api/inquiries
        mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Demo Visitor",
                                  "email": "not-an-email",
                                  "message": "Need a studio site"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        // 2. Valid project inquiry succeeds with 201 Created
        MvcResult inquiryResult = mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Exam Evaluator",
                                  "email": "evaluator@angaar.test",
                                  "phone": "+91 99999 00000",
                                  "company": "Evaluator Labs",
                                  "serviceInterest": "Web Engineering",
                                  "budgetRange": "$25k - $50k",
                                  "timeline": "8 weeks",
                                  "message": "Full-stack portfolio and CMS platform inquiry for demo verification."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();

        String id = inquiryResult.getResponse().getContentAsString().replaceAll(".*\"id\":(\\d+).*", "$1");

        // 3. Unauthenticated /admin redirects to /login
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // 4. Unauthenticated /api/admin/inquiries is blocked (401)
        mockMvc.perform(get("/api/admin/inquiries"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanViewSubmittedInquiryServicesAndWorkAliases() throws Exception {
        // Submit inquiry publicly, then verify it appears in /admin and /api/admin/inquiries
        MvcResult created = mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Priya Nair",
                                  "email": "priya@naircloud.io",
                                  "company": "NairCloud",
                                  "serviceInterest": "Performance & Cloud",
                                  "message": "Looking to optimize Core Web Vitals and Spring Boot API latency."
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String id = created.getResponse().getContentAsString().replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Priya Nair")))
                .andExpect(content().string(containsString("NairCloud")));

        mockMvc.perform(get("/api/admin/inquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem("priya@naircloud.io")));

        mockMvc.perform(patch("/api/admin/inquiries/" + id + "/status")
                        .param("status", "IN_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_REVIEW"));

        // Verify services and /api/work aliases
        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(4)));

        mockMvc.perform(get("/api/work")
                        .param("category", "Web Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("metricflow-revenue-workspace"));

        mockMvc.perform(get("/api/work/kuberpay-checkout-redesign"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("KuberPay Merchant Checkout Redesign"));

        mockMvc.perform(get("/api/admin/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}
