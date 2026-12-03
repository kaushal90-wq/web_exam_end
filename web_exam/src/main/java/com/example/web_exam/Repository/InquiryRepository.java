package com.example.web_exam.repository;

import com.example.web_exam.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

}
