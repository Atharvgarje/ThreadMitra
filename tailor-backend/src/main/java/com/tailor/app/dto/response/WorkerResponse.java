package com.tailor.app.dto.response;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class WorkerResponse {

    private Long id;

    private String name;

    private String phone;

    private String role;
}
