package com.example.web_exam.service;

import com.example.web_exam.entity.Service;
import com.example.web_exam.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@org.springframework.stereotype.Service
public class ServiceManager {
    private final ServiceRepository repo;
    public ServiceManager(ServiceRepository repo) { this.repo = repo; }
    public List<Service> all() { return repo.findAll(); }
    public Service create(Service item) { item.setId(null); return repo.save(item); }
    public Service update(Long id, Service item) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        item.setId(id); return repo.save(item);
    }
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        repo.deleteById(id);
    }
}
