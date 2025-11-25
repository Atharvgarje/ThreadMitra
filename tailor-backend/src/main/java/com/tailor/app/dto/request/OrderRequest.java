package com.tailor.app.dto.request;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequest {

    private Long customerId;

    private Long measurementId;

    private String itemType;

    private Double price;

    private Double advance;

    private String deliveryDate;  // format: yyyy-MM-dd

    private boolean urgent;
}
