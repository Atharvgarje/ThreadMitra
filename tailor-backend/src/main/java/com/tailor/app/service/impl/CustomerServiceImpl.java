package com.tailor.app.service.impl;

import com.tailor.app.dto.request.CustomerRequest;
import com.tailor.app.dto.response.CustomerResponse;
import com.tailor.app.entity.Customer;
import com.tailor.app.exception.NotFoundException;
import com.tailor.app.mapper.CustomerMapper;
import com.tailor.app.repository.CustomerRepository;
import com.tailor.app.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    public CustomerResponse create(CustomerRequest request) {
        Customer entity = customerMapper.toEntity(request);
        Customer saved = customerRepository.save(entity);
        return customerMapper.toResponse(saved);
    }

    @Override
    public CustomerResponse getById(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        return customerMapper.toResponse(c);
    }

    @Override
    public List<CustomerResponse> getAll() {
        return customerRepository.findAll()
                .stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        // === SAFEGUARDS ===

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }

        if (request.getPhone() == null || !request.getPhone().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be 10 digits");
        }

        if (request.getAddress() == null || request.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }

        // Only update if changed (optional but professional)
        boolean changed = false;

        if (!existing.getName().equals(request.getName())) {
            existing.setName(request.getName());
            changed = true;
        }

        if (!existing.getPhone().equals(request.getPhone())) {
            existing.setPhone(request.getPhone());
            changed = true;
        }

        if (!existing.getAddress().equals(request.getAddress())) {
            existing.setAddress(request.getAddress());
            changed = true;
        }

        if (!changed) {
            // No changes, no SQL hit
            return customerMapper.toResponse(existing);
        }

        Customer saved = customerRepository.save(existing);
        return customerMapper.toResponse(saved);
    }


    @Override
    public void delete(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        if (!c.getOrders().isEmpty()) {
            throw new IllegalStateException("Cannot delete customer. Customer has existing orders.");
        }

        customerRepository.delete(c);
    }

}
