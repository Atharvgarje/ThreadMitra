package com.tailor.app.mapper;

import com.tailor.app.entity.OrderEntity;
import com.tailor.app.dto.response.OrderResponse;
import com.tailor.app.dto.response.WorkerResponse;
import com.tailor.app.dto.response.CustomerResponse;
import org.springframework.stereotype.Component;
@Component
public class OrderMapper {

    public OrderResponse toResponse(OrderEntity o) {
        return OrderResponse.builder()
                .id(o.getId())
                .itemType(o.getItemType())
                .price(o.getPrice())
                .advance(o.getAdvance())
                .balance(o.getBalance())
                .status(o.getStatus().name())
                .deliveryDate(o.getDeliveryDate() == null ? null : o.getDeliveryDate().toString())
                .urgent(o.isUrgent())

                .customer(o.getCustomer() == null ? null :
                        CustomerResponse.builder()
                                .id(o.getCustomer().getId())
                                .name(o.getCustomer().getName())
                                .phone(o.getCustomer().getPhone())
                                .address(o.getCustomer().getAddress())
                                .build()
                )

                .worker(o.getAssignedWorker() == null ? null :
                        WorkerResponse.builder()
                                .id(o.getAssignedWorker().getId())
                                .name(o.getAssignedWorker().getName())
                                .build()
                )

                .build();
    }
}

