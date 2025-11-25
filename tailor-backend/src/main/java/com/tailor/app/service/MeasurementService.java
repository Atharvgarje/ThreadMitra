package com.tailor.app.service;

import com.tailor.app.dto.request.MeasurementRequest;
import com.tailor.app.dto.response.MeasurementResponse;

import java.util.List;

public interface MeasurementService {

    MeasurementResponse create(MeasurementRequest request);

    MeasurementResponse getById(Long id);

    List<MeasurementResponse> getAll();
    
    MeasurementResponse update(Long id, MeasurementRequest request);

    void delete(Long id);
}
