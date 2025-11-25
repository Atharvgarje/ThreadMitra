package com.tailor.app.dto.request;

import com.tailor.app.entity.OrderStatus;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderStatusUpdateRequest {

    private OrderStatus status;
}
