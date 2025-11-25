package com.tailor.app.dto.response;

import lombok.*;
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {

    private Long id;

    private String itemType;
    private Double price;
    private Double advance;
    private Double balance;
    private String status;
    private String deliveryDate;
    private boolean urgent;

    private CustomerResponse customer;
    private WorkerResponse worker;
}

