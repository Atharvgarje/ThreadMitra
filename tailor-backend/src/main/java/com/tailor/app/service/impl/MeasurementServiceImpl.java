package com.tailor.app.service.impl;



import com.tailor.app.dto.request.MeasurementRequest;
import com.tailor.app.dto.response.MeasurementResponse;
import com.tailor.app.entity.Measurement;

import com.tailor.app.exception.NotFoundException;
import com.tailor.app.mapper.MeasurementMapper;
import com.tailor.app.repository.MeasurementRepository;
import com.tailor.app.service.MeasurementService;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeasurementServiceImpl implements MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final MeasurementMapper measurementMapper;

    @Override
    public MeasurementResponse create(MeasurementRequest request) {

        validateRequest(request, true);

        // Optional: prevent duplicate measurement type
        if (measurementRepository.existsByItemTypeIgnoreCase(request.getItemType())) {
            throw new IllegalArgumentException("Measurement for this item type already exists");
        }

        Measurement entity = measurementMapper.toEntity(request);
        Measurement saved = measurementRepository.save(entity);
        return measurementMapper.toResponse(saved);
    }

    @Override
    public MeasurementResponse getById(Long id) {
        Measurement m = measurementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Measurement not found"));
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

        validateRequest(request, false);

        Measurement m = measurementRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Measurement not found"));

        // Optional: block duplicate itemType on update
        if (measurementRepository.existsByItemTypeIgnoreCase(request.getItemType())
                && !m.getItemType().equalsIgnoreCase(request.getItemType())) {
            throw new IllegalArgumentException("Another measurement with this item type already exists");
        }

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


    /* ===================== SAFEGUARDS ===================== */

    private void validateRequest(MeasurementRequest req, boolean isCreate) {

        if (req == null)
            throw new IllegalArgumentException("Request cannot be null");

        if (req.getItemType() == null || req.getItemType().trim().isEmpty())
            throw new IllegalArgumentException("Item type cannot be empty");

        if (req.getFieldsJson() == null || req.getFieldsJson().trim().isEmpty())
            throw new IllegalArgumentException("Measurement fields JSON cannot be empty");

        // Validate JSON structure
        if (!isValidJson(req.getFieldsJson())) {
            throw new IllegalArgumentException("Invalid fieldsJson format. Must be valid JSON.");
        }
    }

    private boolean isValidJson(String json) {
        try {
            new ObjectMapper().readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

