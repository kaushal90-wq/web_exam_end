package com.example.web_exam.controller;

import com.example.web_exam.service.MockStudioDashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the Angaar Labs Studio CMS Admin & Overview Dashboard using mock/placeholder data.
 */
@Controller
public class DashboardController {

    private final MockStudioDashboardService dashboardService;

    public DashboardController(MockStudioDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("metrics", dashboardService.getOverviewMetrics());
        model.addAttribute("caseStudies", dashboardService.getCaseStudies());
        model.addAttribute("services", dashboardService.getServices());
        model.addAttribute("inquiries", dashboardService.getInquiries());
        model.addAttribute("caseStudyCategories", dashboardService.getCaseStudyCategories());
        model.addAttribute("inquiryStatuses", dashboardService.getInquiryStatuses());
        return "dashboard";
    }
}
