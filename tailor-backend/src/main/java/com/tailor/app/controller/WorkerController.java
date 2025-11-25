package com.tailor.app.controller;

import com.tailor.app.dto.request.WorkerRequest;
import com.tailor.app.dto.response.WorkerResponse;
import com.tailor.app.service.WorkerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @PostMapping
    public ResponseEntity<WorkerResponse> create(@RequestBody @Valid WorkerRequest request) {
        return ResponseEntity.status(201).body(workerService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(workerService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<WorkerResponse>> getAll() {
        return ResponseEntity.ok(workerService.getAll());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<WorkerResponse> update(@PathVariable Long id, @RequestBody @Valid WorkerRequest request) {
        return ResponseEntity.ok(workerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workerService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
