package com.example.web_exam;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.web_exam.config.DashboardSecurityConfig;
import com.example.web_exam.controller.DashboardController;
import com.example.web_exam.service.MockStudioDashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DashboardController.class)
@Import({MockStudioDashboardService.class, DashboardSecurityConfig.class})
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dashboardRendersOverviewMetricsCaseStudiesAndInquiries() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("metrics", "caseStudies", "services", "inquiries"))
                .andExpect(content().string(containsString("Studio Admin &amp; Overview Dashboard")))
                .andExpect(content().string(containsString("VedaGrid Energy Operations Console")))
                .andExpect(content().string(containsString("OrbitFreight Logistics")));
    }
}
