package com.tailor.app.dto.request;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class WorkerRequest {

    private String name;

    private String phone;

    // CUTTING / STITCHING / BOTH
    private String role;
}
