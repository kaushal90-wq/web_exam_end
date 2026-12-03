package com.example.web_exam.service;

import com.example.web_exam.entity.Inquiry;
import com.example.web_exam.model.CaseStudy;
import com.example.web_exam.repository.CaseStudyRepository;
import com.example.web_exam.repository.InquiryRepository;
import com.example.web_exam.repository.ServiceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Live JPA-backed studio dashboard service aggregating CaseStudy, Service, and Inquiry entities.
 */
@Service
public class StudioDashboardService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final CaseStudyRepository caseStudyRepository;
    private final ServiceRepository serviceRepository;
    private final InquiryRepository inquiryRepository;

    public StudioDashboardService(
            CaseStudyRepository caseStudyRepository,
            ServiceRepository serviceRepository,
            InquiryRepository inquiryRepository
    ) {
        this.caseStudyRepository = caseStudyRepository;
        this.serviceRepository = serviceRepository;
        this.inquiryRepository = inquiryRepository;
    }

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
            long linkedCaseStudies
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

    @Transactional(readOnly = true)
    public DashboardMetrics getOverviewMetrics() {
        long totalStudies = caseStudyRepository.count();
        long publishedCount = caseStudyRepository.countByPublishedTrue();
        long activeServices = serviceRepository.findByActiveTrueOrderByIdAsc().size();
        List<Inquiry> inquiries = inquiryRepository.findAllByOrderByCreatedAtDesc();
        long newInquiries = inquiries.stream()
                .filter(i -> "NEW".equalsIgnoreCase(i.getStatus()) || "PENDING".equalsIgnoreCase(i.getStatus()))
                .count();

        return new DashboardMetrics(
                publishedCount,
                totalStudies,
                activeServices,
                newInquiries,
                inquiries.size(),
                "< 4 hrs",
                "Live DB"
        );
    }

    @Transactional(readOnly = true)
    public List<CaseStudyItem> getCaseStudies() {
        return caseStudyRepository.findAll(Sort.by(Sort.Order.desc("featured"), Sort.Order.asc("displayOrder"), Sort.Order.desc("id")))
                .stream()
                .map(this::toCaseStudyItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServiceItem> getServices() {
        List<CaseStudy> allStudies = caseStudyRepository.findAll();
        return serviceRepository.findAll(Sort.by(Sort.Order.asc("id")))
                .stream()
                .map(srv -> {
                    long linked = allStudies.stream()
                            .filter(cs -> cs.getServiceCategory() != null
                                    && cs.getServiceCategory().equalsIgnoreCase(srv.getName()))
                            .count();
                    return new ServiceItem(
                            srv.getId(),
                            srv.getName(),
                            srv.getSlug() != null ? srv.getSlug() : CaseStudyService.slugify(srv.getName()),
                            srv.getBadgeCode() != null ? srv.getBadgeCode() : String.format("%02d / STUDIO", srv.getId()),
                            srv.getTypicalTimeline() != null ? srv.getTypicalTimeline() : "4-10 weeks",
                            srv.isActive(),
                            linked
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InquiryItem> getInquiries() {
        return inquiryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toInquiryItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getCaseStudyCategories() {
        return caseStudyRepository.findAllDistinctServiceCategories();
    }

    public List<String> getInquiryStatuses() {
        return List.of("NEW", "IN_REVIEW", "REPLIED", "ARCHIVED");
    }

    private CaseStudyItem toCaseStudyItem(CaseStudy cs) {
        String stack = cs.getTags() != null && !cs.getTags().isEmpty()
                ? String.join(", ", cs.getTags())
                : cs.getIndustry();
        String outcome = cs.getImpactMetric() != null && !cs.getImpactMetric().isBlank()
                ? cs.getImpactMetric() + " · " + cs.getSummary()
                : cs.getSummary();
        return new CaseStudyItem(
                cs.getId(),
                cs.getTitle(),
                cs.getSlug(),
                cs.getClientName(),
                cs.getServiceCategory(),
                cs.isPublished() ? "PUBLISHED" : "DRAFT",
                cs.isFeatured(),
                String.valueOf(cs.getProjectYear()),
                cs.getDuration() != null ? cs.getDuration() : "Studio Sprint",
                outcome,
                stack
        );
    }

    private InquiryItem toInquiryItem(Inquiry inq) {
        String formattedTime = inq.getCreatedAt() != null ? inq.getCreatedAt().format(DATE_FORMATTER) : "Just now";
        return new InquiryItem(
                inq.getId(),
                inq.getName(),
                inq.getEmail(),
                inq.getCompany() != null && !inq.getCompany().isBlank() ? inq.getCompany() : "Direct Inquiry",
                inq.getServiceInterest() != null && !inq.getServiceInterest().isBlank() ? inq.getServiceInterest() : "General Web Project",
                inq.getBudgetRange() != null && !inq.getBudgetRange().isBlank() ? inq.getBudgetRange() : "To be scoped",
                inq.getTimeline() != null && !inq.getTimeline().isBlank() ? inq.getTimeline() : "Flexible",
                inq.getMessage(),
                inq.getStatus() != null ? inq.getStatus() : "NEW",
                formattedTime
        );
    }
}
