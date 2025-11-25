package com.tailor.app.dto.response;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerResponse {

    private Long id;

    private String name;

    private String phone;

    private String address;

    private String createdAt;
}
