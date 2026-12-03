package com.example.web_exam.service;

import com.example.web_exam.entity.Service;
import com.example.web_exam.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@org.springframework.stereotype.Service
public class ServiceManager {

    private final ServiceRepository repo;

    public ServiceManager(ServiceRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Service> all() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Service> active() {
        return repo.findByActiveTrueOrderByIdAsc();
    }

    @Transactional
    public Service create(Service item) {
        item.setId(null);
        if (item.getSlug() == null || item.getSlug().isBlank()) {
            item.setSlug(CaseStudyService.slugify(item.getName()));
        }
        return repo.save(item);
    }

    @Transactional
    public Service update(Long id, Service item) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found");
        }
        item.setId(id);
        return repo.save(item);
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found");
        }
        repo.deleteById(id);
    }
}
