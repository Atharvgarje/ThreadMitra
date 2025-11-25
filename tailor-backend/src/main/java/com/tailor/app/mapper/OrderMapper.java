package com.tailor.app.mapper;

import com.tailor.app.entity.OrderEntity;
import com.tailor.app.dto.response.OrderResponse;
import com.tailor.app.dto.response.CustomerResponse;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toResponse(OrderEntity o) {

        CustomerResponse cr = null;
        if (o.getCustomer() != null) {
            cr = CustomerResponse.builder()
                    .id(o.getCustomer().getId())
                    .name(o.getCustomer().getName())
                    .phone(o.getCustomer().getPhone())
                    .address(o.getCustomer().getAddress())
                    .createdAt(o.getCustomer().getCreatedAt() == null ? null : o.getCustomer().getCreatedAt().toString())
                    .build();
        }

        return OrderResponse.builder()
                .id(o.getId())
                .customer(cr)
                .customerName(o.getCustomer() == null ? null : o.getCustomer().getName())
                .customerPhone(o.getCustomer() == null ? null : o.getCustomer().getPhone())
                .itemType(o.getItemType())
                .price(o.getPrice())
                .advance(o.getAdvance())
                .balance(o.getBalance())
                .deliveryDate(o.getDeliveryDate() == null ? null : o.getDeliveryDate().toString())
                .status(o.getStatus() == null ? null : o.getStatus().name())
                .urgent(o.isUrgent())
                .workerId(o.getAssignedWorker() == null ? null : o.getAssignedWorker().getId())
                .workerName(o.getAssignedWorker() == null ? null : o.getAssignedWorker().getName())
                .createdAt(o.getCreatedAt() == null ? null : o.getCreatedAt().toString())
                .build();

    }
}
