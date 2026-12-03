package com.example.web_exam.service;

import com.example.web_exam.entity.Inquiry;
import com.example.web_exam.repository.InquiryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class InquiryService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("NEW", "IN_REVIEW", "REPLIED", "ARCHIVED", "PENDING");

    private final InquiryRepository repo;

    public InquiryService(InquiryRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Inquiry saveInquiry(Inquiry inquiry) {
        inquiry.setId(null);
        inquiry.setStatus("NEW");
        inquiry.setCreatedAt(LocalDateTime.now());
        return repo.save(inquiry);
    }

    @Transactional(readOnly = true)
    public List<Inquiry> getAllInquiries() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Inquiry updateStatus(Long id, String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Inquiry status is required");
        }
        String normalized = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported inquiry status: " + normalized);
        }
        Inquiry inquiry = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inquiry not found"));
        inquiry.setStatus(normalized);
        return repo.save(inquiry);
    }
}
