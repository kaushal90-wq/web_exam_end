package com.example.web_exam.config;

import com.example.web_exam.model.CaseStudy;
import com.example.web_exam.repository.CaseStudyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

/**
 * Seeds representative Angaar Labs Studio case studies when the table is empty.
 */
@Configuration
public class CaseStudyDataInitializer {

    @Bean
    public CommandLineRunner seedCaseStudies(CaseStudyRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            CaseStudy kuberPay = createStudy(
                    "KuberPay Merchant Checkout Redesign",
                    "kuberpay-checkout-redesign",
                    "KuberPay Financial",
                    "FinTech",
                    "UI/UX & Design Systems",
                    "Rebuilt a fragmented multi-step payment portal into a token-driven, accessible checkout experience for 40,000+ merchants.",
                    "Legacy checkout screens suffered from 38% mobile drop-off, inconsistent component spacing, and poor keyboard focus states for assistive technologies.",
                    "Authored a cross-product CSS design token library, consolidated validation flows to single-screen progressive disclosure, and audited every interactive control against WCAG 2.1 AA.",
                    "Checkout completion climbed from 62% to 88% in 60 days, while merchant support tickets around payment errors dropped by 47%.",
                    "+42% Checkout Conversion",
                    2026,
                    "10 weeks",
                    "https://kuberpay.example.com",
                    "#e85d3f",
                    Set.of("Design Tokens", "Accessibility", "TypeScript", "Spring Boot"),
                    true,
                    true,
                    1
            );

            CaseStudy pulseCare = createStudy(
                    "PulseCare Telehealth Patient Portal",
                    "pulsecare-telehealth-portal",
                    "PulseCare Diagnostics",
                    "Healthcare",
                    "Full-Stack Platform",
                    "Engineered a HIPAA-conscious appointment scheduling, lab report delivery, and clinician triage platform.",
                    "Patients waited up to 14 minutes on phone queues to reschedule diagnostics or retrieve lab PDFs because portal records lived in isolated regional databases.",
                    "Designed a unified Spring Boot and MySQL service layer with role-scoped access control, server-rendered Thymeleaf portals, and instant status notifications.",
                    "Self-service bookings rose to 79% of all lab visits and average page load time remained under 420ms on 3G mobile connections.",
                    "79% Self-Service Bookings",
                    2026,
                    "14 weeks",
                    "https://pulsecare.example.com",
                    "#0f766e",
                    Set.of("Spring Boot", "Thymeleaf", "MySQL", "Spring Security"),
                    true,
                    true,
                    2
            );

            CaseStudy craftCart = createStudy(
                    "VerveCraft Headless Storefront",
                    "vervecraft-headless-storefront",
                    "VerveCraft Home Goods",
                    "E-Commerce",
                    "Performance & Cloud",
                    "Cut storefront Largest Contentful Paint by 68% and stabilized flash-sale traffic spikes using edge caching and lean markup.",
                    "Seasonal sales caused database connection exhaustion and 4.8-second initial paint times on mid-range mobile devices.",
                    "Replaced bloated client bundles with semantic HTML, responsive image sizing, Redis catalog caching, and asynchronous cart APIs.",
                    "Sustained 12,000 concurrent shoppers during the winter launch with zero downtime and a 3.2x faster perceived page load.",
                    "3.2x Faster LCP",
                    2025,
                    "8 weeks",
                    "https://vervecraft.example.com",
                    "#2563eb",
                    Set.of("Redis", "React", "Docker", "Performance"),
                    true,
                    true,
                    3
            );

            CaseStudy metricFlow = createStudy(
                    "MetricFlow Revenue Analytics Workspace",
                    "metricflow-revenue-workspace",
                    "MetricFlow Labs",
                    "SaaS",
                    "Web Engineering",
                    "Delivered a multi-tenant cohort filtering and executive reporting suite with keyboard-first navigation.",
                    "Account executives spent hours exporting CSVs because existing dashboards lacked multi-facet filtering and shareable URL query state.",
                    "Built URL-synced filter pipelines, fast JPA specification queries, and accessible keyboard shortcuts across every data table and chart.",
                    "Reduced weekly reporting preparation from 4 hours to 12 minutes per team and increased daily active analyst retention by 34%.",
                    "95% Faster Reporting",
                    2025,
                    "12 weeks",
                    "https://metricflow.example.com",
                    "#7c3aed",
                    Set.of("Spring Boot", "TypeScript", "MySQL", "Accessibility"),
                    false,
                    true,
                    4
            );

            CaseStudy skillForge = createStudy(
                    "SkillForge Cohort Learning Hub",
                    "skillforge-cohort-hub",
                    "SkillForge Academy",
                    "Education",
                    "Full-Stack Platform",
                    "Created an interactive curriculum catalog, mentor review queue, and student project showcase platform.",
                    "Prospective learners struggled to discover relevant engineering tracks across 60+ scattered course pages.",
                    "Implemented faceted track filtering by skill tag, difficulty, and format alongside a lightweight CMS for curriculum editors.",
                    "Organic course inquiries increased by 56% in the first quarter and editorial publishing time dropped from 2 days to 15 minutes.",
                    "+56% Course Inquiries",
                    2024,
                    "9 weeks",
                    "https://skillforge.example.com",
                    "#d97706",
                    Set.of("Thymeleaf", "Spring Boot", "Design Tokens", "MySQL"),
                    false,
                    true,
                    5
            );

            CaseStudy routeGrid = createStudy(
                    "RouteGrid Fleet Dispatch Console",
                    "routegrid-fleet-dispatch",
                    "RouteGrid Logistics",
                    "Logistics",
                    "Performance & Cloud",
                    "Modernized regional hub dispatch operations with live shipment filtering and fault-tolerant API ingestion.",
                    "Regional coordinators had no single pane to filter delayed manifests across carrier zones, resulting in missed SLA windows.",
                    "Architected an indexed query API with sub-100ms multi-attribute filtering and a responsive mobile triage view for warehouse leads.",
                    "On-time SLA compliance improved by 19 percentage points across 14 distribution hubs within 90 days of rollout.",
                    "99.4% On-Time SLA",
                    2024,
                    "11 weeks",
                    "https://routegrid.example.com",
                    "#059669",
                    Set.of("Spring Boot", "Docker", "Redis", "React"),
                    false,
                    true,
                    6
            );

            CaseStudy novaDraft = createStudy(
                    "NovaBank Open Banking Developer Portal",
                    "novabank-open-banking-portal",
                    "NovaBank Digital",
                    "FinTech",
                    "Web Engineering",
                    "Interactive API sandbox documentation and partner onboarding workflow (internal CMS draft).",
                    "Partner fintech teams required up to 3 weeks of back-and-forth emails before making their first sandbox API call.",
                    "Drafting a self-serve developer portal with live Swagger specs, token provisioning, and interactive request builders.",
                    "Pending final partner launch metrics before public release on the studio portfolio.",
                    "Draft - Pre-Launch",
                    2026,
                    "6 weeks",
                    "",
                    "#475569",
                    Set.of("Spring Boot", "Spring Security", "OpenAPI"),
                    false,
                    false,
                    7
            );

            repository.saveAll(List.of(
                    kuberPay,
                    pulseCare,
                    craftCart,
                    metricFlow,
                    skillForge,
                    routeGrid,
                    novaDraft
            ));
        };
    }

    private CaseStudy createStudy(
            String title,
            String slug,
            String clientName,
            String industry,
            String serviceCategory,
            String summary,
            String challenge,
            String solution,
            String results,
            String impactMetric,
            Integer projectYear,
            String duration,
            String liveUrl,
            String accentColor,
            Set<String> tags,
            boolean featured,
            boolean published,
            Integer displayOrder
    ) {
        CaseStudy study = new CaseStudy();
        study.setTitle(title);
        study.setSlug(slug);
        study.setClientName(clientName);
        study.setIndustry(industry);
        study.setServiceCategory(serviceCategory);
        study.setSummary(summary);
        study.setChallenge(challenge);
        study.setSolution(solution);
        study.setResults(results);
        study.setImpactMetric(impactMetric);
        study.setProjectYear(projectYear);
        study.setDuration(duration);
        study.setLiveUrl(liveUrl != null && !liveUrl.isBlank() ? liveUrl : null);
        study.setAccentColor(accentColor);
        study.setTags(tags);
        study.setFeatured(featured);
        study.setPublished(published);
        study.setDisplayOrder(displayOrder);
        return study;
    }
}
