package com.example.web_exam.controller;

import com.example.web_exam.entity.Service;
import com.example.web_exam.service.ServiceManager;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;

@RestController
public class ServiceController {
    private final ServiceManager service;
    public ServiceController(ServiceManager service) { this.service = service; }
    @GetMapping("/api/services") public List<Service> all() { return service.all(); }
    @PostMapping("/api/admin/services") @ResponseStatus(HttpStatus.CREATED)
    public Service create(@Valid @RequestBody Service item) { return service.create(item); }
    @PutMapping("/api/admin/services/{id}")
    public Service update(@PathVariable Long id, @Valid @RequestBody Service item) { return service.update(id,item); }
    @DeleteMapping("/api/admin/services/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
