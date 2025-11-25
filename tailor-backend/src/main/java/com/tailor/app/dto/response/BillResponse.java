package com.tailor.app.dto.response;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class BillResponse {

    private Long id;
    private Long orderId;
    private String billNumber;
    private Double totalAmount;
    private Double advance;
    private Double balance;
    private String createdAt;
}
