package com.tailor.app.dto.response;

import lombok.*;
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {

    private Long id;

    private CustomerResponse customer;

    private String customerName;
    private String customerPhone;

    private String itemType;

    private Double price;

    private Double advance;

    private Double balance;

    private String deliveryDate;

    private String status;

    private boolean urgent;

    private Long workerId;

    private String workerName;

    private String createdAt;
}
