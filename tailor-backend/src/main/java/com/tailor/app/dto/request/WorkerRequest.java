package com.tailor.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class WorkerRequest {


    @NotBlank(message = "Worker name is required")
    @Size(min = 2, max = 50, message = "Worker name must be between 2 and 50 characters")
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    @NotBlank(message = "Worker role is required")
    @Pattern(
        regexp = "CUTTING|STITCHING|BOTH",
        message = "Role must be one of: CUTTING, STITCHING, BOTH"
    )
    private String role;
}
