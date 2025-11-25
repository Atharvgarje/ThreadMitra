package com.tailor.app.mapper;

import com.tailor.app.entity.Customer;
import com.tailor.app.dto.request.CustomerRequest;
import com.tailor.app.dto.response.CustomerResponse;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequest r) {
        return Customer.builder()
                .name(r.getName())
                .phone(r.getPhone())
                .address(r.getAddress())
                .build();
    }

    public CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .phone(c.getPhone())
                .address(c.getAddress())
                .createdAt(c.getCreatedAt() == null ? null : c.getCreatedAt().toString())
                .build();
    }
}
