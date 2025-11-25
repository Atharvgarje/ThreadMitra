package com.tailor.app.mapper;

import com.tailor.app.entity.Bill;
import com.tailor.app.dto.response.BillResponse;
import org.springframework.stereotype.Component;

@Component
public class BillMapper {

    public BillResponse toResponse(Bill b) {
        return BillResponse.builder()
                .id(b.getId())
                .orderId(b.getOrder().getId())
                .billNumber(b.getBillNumber())
                .totalAmount(b.getTotalAmount())
                .advance(b.getAdvance())
                .balance(b.getBalance())
                .createdAt(b.getCreatedAt() == null ? null : b.getCreatedAt().toString())
                .build();
    }
}
