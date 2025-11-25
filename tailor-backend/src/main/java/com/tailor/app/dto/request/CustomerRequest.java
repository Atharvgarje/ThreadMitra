package com.tailor.app.dto.request;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerRequest {

    private String name;

    private String phone;

    private String address;
}
