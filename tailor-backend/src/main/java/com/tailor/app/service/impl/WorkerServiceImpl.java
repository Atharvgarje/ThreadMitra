package com.tailor.app.service.impl;

import com.tailor.app.exception.NotFoundException;
import com.tailor.app.dto.request.WorkerRequest;
import com.tailor.app.dto.response.WorkerResponse;
import com.tailor.app.entity.Worker;
import com.tailor.app.mapper.WorkerMapper;
import com.tailor.app.repository.WorkerRepository;
import com.tailor.app.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

    private final WorkerRepository workerRepository;
    private final WorkerMapper workerMapper;

    @Override
    public WorkerResponse create(WorkerRequest request) {

        validateWorker(request);

        Worker entity = workerMapper.toEntity(request);
        Worker saved = workerRepository.save(entity);
        return workerMapper.toResponse(saved);
    }

    @Override
    public WorkerResponse getById(Long id) {
        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Worker not found"));
        return workerMapper.toResponse(w);
    }

    @Override
    public List<WorkerResponse> getAll() {
        return workerRepository.findAll()
                .stream()
                .map(workerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public WorkerResponse update(Long id, WorkerRequest request) {

        validateWorker(request);

        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Worker not found"));

        w.setName(request.getName().trim());
        w.setPhone(request.getPhone().trim());
        w.setRole(request.getRole().trim().toUpperCase());

        Worker saved = workerRepository.save(w);
        return workerMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Worker not found"));
        workerRepository.delete(w);
    }

    
    /* =============================
       SAFEGUARD & VALIDATION LOGIC
       ============================= */

    private void validateWorker(WorkerRequest request) {

        if (request == null)
            throw new IllegalArgumentException("Worker data cannot be null");

        if (request.getName() == null || request.getName().trim().isEmpty())
            throw new IllegalArgumentException("Worker name cannot be empty");

        if (request.getPhone() == null || request.getPhone().trim().length() < 7)
            throw new IllegalArgumentException("Invalid phone number");

        if (request.getRole() == null || request.getRole().trim().isEmpty())
            throw new IllegalArgumentException("Worker role cannot be empty");

        String role = request.getRole().trim().toUpperCase();
        if (!role.equals("CUTTING") &&
            !role.equals("STITCHING") &&
            !role.equals("BOTH"))
            throw new IllegalArgumentException("Role must be CUTTING, STITCHING, or BOTH");
    }
}
