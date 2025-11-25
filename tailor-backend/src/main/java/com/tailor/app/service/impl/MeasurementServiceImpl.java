package com.tailor.app.service.impl;

import com.tailor.app.dto.request.MeasurementRequest;
import com.tailor.app.dto.response.MeasurementResponse;
import com.tailor.app.entity.Measurement;
import com.tailor.app.mapper.MeasurementMapper;
import com.tailor.app.repository.MeasurementRepository;
import com.tailor.app.service.MeasurementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.tailor.app.exception.NotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeasurementServiceImpl implements MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final MeasurementMapper measurementMapper;

    @Override
    public MeasurementResponse create(MeasurementRequest request) {
        Measurement entity = measurementMapper.toEntity(request);
        Measurement saved = measurementRepository.save(entity);
        return measurementMapper.toResponse(saved);
    }

    @Override
    public MeasurementResponse getById(Long id) {
        Measurement m = measurementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Measurement not found"));
        return measurementMapper.toResponse(m);
    }

    @Override
    public List<MeasurementResponse> getAll() {
        return measurementRepository.findAll()
                .stream()
                .map(measurementMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public MeasurementResponse update(Long id, MeasurementRequest request) {
        Measurement m = measurementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Measurement not found"));

        m.setItemType(request.getItemType());
        m.setFieldsJson(request.getFieldsJson());

        Measurement saved = measurementRepository.save(m);
        return measurementMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        Measurement m = measurementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Measurement not found"));
        measurementRepository.delete(m);
    }

}
