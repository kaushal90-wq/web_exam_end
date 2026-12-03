package com.example.web_exam.repository;

import com.example.web_exam.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ServiceRepository extends JpaRepository<Service, Long> {

}
