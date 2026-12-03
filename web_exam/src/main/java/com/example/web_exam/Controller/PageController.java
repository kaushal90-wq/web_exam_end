package com.example.web_exam.controller;

import com.example.web_exam.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class PageController {
    private final CaseStudyService cases;
    private final ServiceManager services;
    private final InquiryService inquiries;
    public PageController(CaseStudyService cases, ServiceManager services, InquiryService inquiries) { this.cases=cases; this.services=services; this.inquiries=inquiries; }
    @GetMapping("/") public String home() { return "index"; }
    @GetMapping("/about") public String about() { return "about"; }
    @GetMapping("/contact") public String contact() { return "contact"; }
    @GetMapping("/services") public String services(Model m) { m.addAttribute("services",services.all()); return "services"; }
    @GetMapping("/work") public String work(@RequestParam(required=false) String category, Model m) { m.addAttribute("cases",cases.filter(category)); return "work"; }
    @GetMapping("/work/{slug}") public String detail(@PathVariable String slug,Model m) { m.addAttribute("item",cases.bySlug(slug)); return "case-study"; }
    @GetMapping("/admin") public String admin(Model m) { m.addAttribute("inquiries",inquiries.getAllInquiries()); return "admin"; }
}
