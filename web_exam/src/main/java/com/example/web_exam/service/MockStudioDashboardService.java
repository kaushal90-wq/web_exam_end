package com.example.web_exam.service;

import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Isolated mock data provider for the Angaar Labs Studio Dashboard (PS15).
 * Modeled around CaseStudy, Service, and Inquiry entities so real JPA
 * repositories can replace these methods later without changing templates.
 */
@Service
public class MockStudioDashboardService {

    public record DashboardMetrics(
            long publishedCaseStudies,
            long totalCaseStudies,
            long activeServices,
            long newInquiries,
            long totalInquiries,
            String avgResponseTime,
            String inquiryConversionRate
    ) {}

    public record CaseStudyItem(
            Long id,
            String title,
            String slug,
            String clientName,
            String category,
            String status,
            boolean featured,
            String deliveryYear,
            String duration,
            String outcomeSummary,
            String techStack
    ) {}

    public record ServiceItem(
            Long id,
            String title,
            String slug,
            String badgeCode,
            String typicalTimeline,
            boolean active,
            int linkedCaseStudies
    ) {}

    public record InquiryItem(
            Long id,
            String senderName,
            String senderEmail,
            String company,
            String serviceInterest,
            String budgetRange,
            String timeline,
            String scopeSummary,
            String status,
            String submittedAt
    ) {}

    public DashboardMetrics getOverviewMetrics() {
        List<CaseStudyItem> studies = getCaseStudies();
        List<ServiceItem> services = getServices();
        List<InquiryItem> inquiries = getInquiries();

        long publishedCount = studies.stream()
                .filter(s -> "PUBLISHED".equalsIgnoreCase(s.status()))
                .count();
        long activeServices = services.stream()
                .filter(ServiceItem::active)
                .count();
        long newInquiries = inquiries.stream()
                .filter(i -> "NEW".equalsIgnoreCase(i.status()))
                .count();

        return new DashboardMetrics(
                publishedCount,
                studies.size(),
                activeServices,
                newInquiries,
                inquiries.size(),
                "4.2 hrs",
                "38%"
        );
    }

    public List<CaseStudyItem> getCaseStudies() {
        return List.of(
                new CaseStudyItem(
                        1L,
                        "VedaGrid Energy Operations Console",
                        "vedagrid-energy-console",
                        "VedaGrid Renewables",
                        "Web Apps",
                        "PUBLISHED",
                        true,
                        "2026",
                        "10 weeks",
                        "62% faster fault triage across 140+ solar microgrids",
                        "Spring Boot, MySQL, Thymeleaf, Design Tokens"
                ),
                new CaseStudyItem(
                        2L,
                        "KalaCraft Design System & Storefront",
                        "kalacraft-design-system",
                        "KalaCraft Collective",
                        "Design Systems",
                        "PUBLISHED",
                        true,
                        "2026",
                        "7 weeks",
                        "98 Lighthouse Accessibility · +38% mobile checkout",
                        "CSS Design Tokens, Spring MVC, ARIA, ES6"
                ),
                new CaseStudyItem(
                        3L,
                        "NirmalPay B2B Treasury Portal",
                        "nirmalpay-b2b-treasury",
                        "NirmalPay FinTech",
                        "Web Apps",
                        "PUBLISHED",
                        true,
                        "2025",
                        "12 weeks",
                        "Zero duplicate payouts · 4.2x faster month-end close",
                        "Spring Security, JPA, MySQL, OpenAPI"
                ),
                new CaseStudyItem(
                        4L,
                        "Aarogyam Clinical Intake & Triage",
                        "aarogyam-clinical-intake",
                        "Aarogyam Health Network",
                        "AI & Data",
                        "PUBLISHED",
                        false,
                        "2025",
                        "8 weeks",
                        "51% shorter lobby wait · 99.2% intake accuracy",
                        "Spring Boot, Bean Validation, Thymeleaf"
                ),
                new CaseStudyItem(
                        5L,
                        "Zayka Direct Wholesale Marketplace",
                        "zayka-wholesale-marketplace",
                        "Zayka Foods",
                        "E-Commerce",
                        "PUBLISHED",
                        false,
                        "2025",
                        "9 weeks",
                        "+64% weekly mobile reorders · 18 min pack SLA",
                        "Spring MVC, MySQL, Responsive Grid, REST"
                ),
                new CaseStudyItem(
                        6L,
                        "Sutradhar Monograph Archive Engine",
                        "sutradhar-monograph-archive",
                        "Sutradhar Cultural Trust",
                        "Design Systems",
                        "DRAFT",
                        false,
                        "2026",
                        "6 weeks",
                        "18,000+ indexed works · WCAG AA compliant",
                        "Thymeleaf, Spring Data JPA, Reduced Motion"
                )
        );
    }

    public List<ServiceItem> getServices() {
        return List.of(
                new ServiceItem(1L, "Product Engineering & Full-Stack Web", "product-engineering", "01 / BUILD", "6–12 weeks", true, 3),
                new ServiceItem(2L, "Design Systems & Brand Interfaces", "design-systems", "02 / CRAFT", "4–8 weeks", true, 2),
                new ServiceItem(3L, "Commerce & Subscription Platforms", "commerce-platforms", "03 / SCALE", "8–14 weeks", true, 1),
                new ServiceItem(4L, "AI Workflows & Data Dashboards", "ai-dashboards", "04 / INTEL", "5–10 weeks", true, 1)
        );
    }

    public List<InquiryItem> getInquiries() {
        return List.of(
                new InquiryItem(
                        101L,
                        "Rhea Kapoor",
                        "rhea@orbitfreight.io",
                        "OrbitFreight Logistics",
                        "Product Engineering & Full-Stack Web",
                        "$25k – $50k",
                        "6–10 weeks",
                        "Replace internal shipment exception tracker with a Spring Boot portal and customer status timeline.",
                        "NEW",
                        "Today, 14:20"
                ),
                new InquiryItem(
                        102L,
                        "Arjun Deshmukh",
                        "arjun@meridianpay.in",
                        "Meridian Pay",
                        "Design Systems & Brand Interfaces",
                        "$15k – $25k",
                        "4–6 weeks",
                        "Unify marketing and merchant onboarding tokens with full keyboard navigation and WCAG AA contrast.",
                        "NEW",
                        "Today, 11:05"
                ),
                new InquiryItem(
                        103L,
                        "Vikramaditya Rao",
                        "vikram@monolithpress.in",
                        "Monolith Press",
                        "Design Systems & Brand Interfaces",
                        "$15k – $25k",
                        "4–6 weeks",
                        "Editorial subscription site relaunch with filterable issue archive and reduced-motion polish.",
                        "IN_REVIEW",
                        "Yesterday, 17:45"
                ),
                new InquiryItem(
                        104L,
                        "Meera Krishnan",
                        "meera@kaveribotanicals.com",
                        "Kaveri Botanicals",
                        "Commerce & Subscription Platforms",
                        "$50k+",
                        "10–14 weeks",
                        "Custom wholesale + DTC storefront with subscription refills and regional warehouse routing.",
                        "REPLIED",
                        "01 Dec 2026"
                ),
                new InquiryItem(
                        105L,
                        "Samarth Kulkarni",
                        "samarth@prakritigrid.org",
                        "Prakriti Energy",
                        "AI Workflows & Data Dashboards",
                        "$25k – $50k",
                        "8–12 weeks",
                        "Executive telemetry dashboard summarizing district solar load forecasts and maintenance tickets.",
                        "ARCHIVED",
                        "28 Nov 2026"
                )
        );
    }

    public List<String> getCaseStudyCategories() {
        return getCaseStudies().stream()
                .map(CaseStudyItem::category)
                .distinct()
                .toList();
    }

    public List<String> getInquiryStatuses() {
        return List.of("NEW", "IN_REVIEW", "REPLIED", "ARCHIVED");
    }
}
