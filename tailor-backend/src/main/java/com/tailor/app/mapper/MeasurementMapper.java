package com.tailor.app.mapper;

import com.tailor.app.entity.Measurement;
import com.tailor.app.dto.request.MeasurementRequest;
import com.tailor.app.dto.response.MeasurementResponse;
import org.springframework.stereotype.Component;

@Component
public class MeasurementMapper {

    public Measurement toEntity(MeasurementRequest r) {
        return Measurement.builder()
                .itemType(r.getItemType())
                .fieldsJson(r.getFieldsJson())
                .build();
    }

    public MeasurementResponse toResponse(Measurement m) {
        return MeasurementResponse.builder()
                .id(m.getId())
                .itemType(m.getItemType())
                .fieldsJson(m.getFieldsJson())
                .createdAt(m.getCreatedAt() == null ? null : m.getCreatedAt().toString())
                .build();
    }
}
