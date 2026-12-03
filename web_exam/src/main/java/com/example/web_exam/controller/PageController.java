package com.example.web_exam.controller;

import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.service.CaseStudyService;
import com.example.web_exam.service.ServiceManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves public Angaar Labs Studio pages: Home (/), Services (/services), About (/about), and Contact (/contact).
 */
@Controller
public class PageController {

    private final CaseStudyService caseStudyService;
    private final ServiceManager serviceManager;

    public PageController(CaseStudyService caseStudyService, ServiceManager serviceManager) {
        this.caseStudyService = caseStudyService;
        this.serviceManager = serviceManager;
    }

    @GetMapping("/")
    public String home(Model model) {
        CaseStudyPageResponse featured = caseStudyService.getPublishedCaseStudies(
                null, null, null, null, true, null, "featured", 0, 3
        );
        model.addAttribute("featuredStudies", featured.items());
        model.addAttribute("services", serviceManager.active());
        model.addAttribute("activePage", "home");
        return "index";
    }

    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("services", serviceManager.active());
        model.addAttribute("activePage", "services");
        return "services";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("activePage", "about");
        return "about";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("services", serviceManager.active());
        model.addAttribute("activePage", "contact");
        return "contact";
    }
}
