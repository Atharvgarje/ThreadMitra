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

        // Update fields (we replace values — if you want partial updates, check nulls)
        existing.setName(request.getName());
        existing.setPhone(request.getPhone());
        existing.setAddress(request.getAddress());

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
