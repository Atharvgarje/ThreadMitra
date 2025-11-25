package com.tailor.app.controller;

import com.tailor.app.dto.request.MeasurementRequest;
import com.tailor.app.dto.response.MeasurementResponse;
import com.tailor.app.service.MeasurementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/measurements")
@RequiredArgsConstructor
public class MeasurementController {

    private final MeasurementService measurementService;

    @PostMapping
    public ResponseEntity<MeasurementResponse> create(@RequestBody @Valid MeasurementRequest request) {
        return ResponseEntity.status(201).body(measurementService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MeasurementResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(measurementService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<MeasurementResponse>> getAll() {
        return ResponseEntity.ok(measurementService.getAll());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<MeasurementResponse> update(@PathVariable Long id, @RequestBody @Valid MeasurementRequest request) {
        return ResponseEntity.ok(measurementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        measurementService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
