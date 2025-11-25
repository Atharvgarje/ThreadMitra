package com.tailor.app.service;

import com.tailor.app.dto.request.WorkerRequest;
import com.tailor.app.dto.response.WorkerResponse;

import java.util.List;

public interface WorkerService {

    WorkerResponse create(WorkerRequest request);

    WorkerResponse getById(Long id);

    List<WorkerResponse> getAll();
    
    WorkerResponse update(Long id, WorkerRequest request);

    void delete(Long id);

}
