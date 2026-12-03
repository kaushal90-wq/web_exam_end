package com.example.web_exam.controller;

import com.example.web_exam.service.StudioDashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the unified Angaar Labs Studio CMS Admin Overview (/admin and /dashboard)
 * backed by live CaseStudy, Service, and Inquiry database records.
 */
@Controller
public class DashboardController {

    private final StudioDashboardService dashboardService;

    public DashboardController(StudioDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/admin", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("metrics", dashboardService.getOverviewMetrics());
        model.addAttribute("caseStudies", dashboardService.getCaseStudies());
        model.addAttribute("services", dashboardService.getServices());
        model.addAttribute("inquiries", dashboardService.getInquiries());
        model.addAttribute("caseStudyCategories", dashboardService.getCaseStudyCategories());
        model.addAttribute("inquiryStatuses", dashboardService.getInquiryStatuses());
        model.addAttribute("activePage", "admin");
        return "dashboard";
    }
}
