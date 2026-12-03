package com.example.web_exam.repository;

import com.example.web_exam.entity.CaseStudy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CaseStudyRepository extends JpaRepository<CaseStudy, Long> {
    List<CaseStudy> findByCategoryIgnoreCase(String category);
    Optional<CaseStudy> findBySlug(String slug);
}
