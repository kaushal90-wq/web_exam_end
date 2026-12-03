package com.example.web_exam.controller;

import com.example.web_exam.entity.Service;
import com.example.web_exam.service.ServiceManager;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ServiceController {

    private final ServiceManager service;

    public ServiceController(ServiceManager service) {
        this.service = service;
    }

    @GetMapping("/api/services")
    public List<Service> all() {
        return service.all();
    }

    @PostMapping("/api/admin/services")
    @ResponseStatus(HttpStatus.CREATED)
    public Service create(@Valid @RequestBody Service item) {
        return service.create(item);
    }

    @PutMapping("/api/admin/services/{id}")
    public Service update(@PathVariable Long id, @Valid @RequestBody Service item) {
        return service.update(id, item);
    }

    @DeleteMapping("/api/admin/services/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
