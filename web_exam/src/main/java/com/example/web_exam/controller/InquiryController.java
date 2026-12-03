package com.example.web_exam.controller;

import com.example.web_exam.entity.Inquiry;
import com.example.web_exam.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class InquiryController {

    private final InquiryService service;

    public InquiryController(InquiryService service) {
        this.service = service;
    }

    @PostMapping("/api/inquiries")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> submit(@Valid @RequestBody Inquiry inquiry) {
        Inquiry saved = service.saveInquiry(inquiry);
        return Map.of(
                "id", saved.getId(),
                "status", saved.getStatus(),
                "message", "Thank you! Your project inquiry has been received and logged for our studio team."
        );
    }

    @GetMapping("/api/admin/inquiries")
    public List<Inquiry> all() {
        return service.getAllInquiries();
    }

    @PatchMapping("/api/admin/inquiries/{id}/status")
    public Inquiry updateStatus(@PathVariable Long id, @RequestParam String status) {
        return service.updateStatus(id, status);
    }
}
