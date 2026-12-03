package com.example.web_exam.service;

import com.example.web_exam.entity.Inquiry;
import com.example.web_exam.repository.InquiryRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class InquiryService {
    private final InquiryRepository repo;
    public InquiryService(InquiryRepository repo) { this.repo=repo; }
    public Inquiry saveInquiry(Inquiry inquiry) {
        inquiry.setId(null); inquiry.setStatus("PENDING"); inquiry.setCreatedAt(LocalDateTime.now());
        return repo.save(inquiry);
    }
    public List<Inquiry> getAllInquiries() { return repo.findAll(); }
}
