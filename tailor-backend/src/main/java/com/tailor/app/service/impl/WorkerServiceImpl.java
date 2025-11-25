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
        Worker entity = workerMapper.toEntity(request);
        Worker saved = workerRepository.save(entity);
        return workerMapper.toResponse(saved);
    }

    @Override
    public WorkerResponse getById(Long id) {
        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Worker not found"));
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
        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Worker not found"));

        w.setName(request.getName());
        w.setPhone(request.getPhone());
        w.setRole(request.getRole());

        Worker saved = workerRepository.save(w);
        return workerMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        Worker w = workerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Worker not found"));
        workerRepository.delete(w);
    }

}

