package com.tailor.app.mapper;

import com.tailor.app.entity.Worker;
import com.tailor.app.dto.request.WorkerRequest;
import com.tailor.app.dto.response.WorkerResponse;
import org.springframework.stereotype.Component;

@Component
public class WorkerMapper {

    public Worker toEntity(WorkerRequest r) {
        return Worker.builder()
                .name(r.getName())
                .phone(r.getPhone())
                .role(r.getRole())
                .build();
    }

    public WorkerResponse toResponse(Worker w) {
        return WorkerResponse.builder()
                .id(w.getId())
                .name(w.getName())
                .phone(w.getPhone())
                .role(w.getRole())
                .build();
    }
}
