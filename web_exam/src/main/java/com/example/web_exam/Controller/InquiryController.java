package com.example.web_exam.controller;

import com.example.web_exam.entity.Inquiry;
import com.example.web_exam.service.InquiryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
public class InquiryController {
    private final InquiryService service;
    public InquiryController(InquiryService service) { this.service=service; }
    @PostMapping("/api/inquiries") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> submit(@Valid @RequestBody Inquiry inquiry) {
        Inquiry saved=service.saveInquiry(inquiry);
        return Map.of("id",saved.getId(),"message","Inquiry submitted successfully");
    }
    @GetMapping("/api/admin/inquiries")
    public List<Inquiry> all() { return service.getAllInquiries(); }
}
