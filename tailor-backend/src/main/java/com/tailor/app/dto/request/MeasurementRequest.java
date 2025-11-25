package com.tailor.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MeasurementRequest {

	@NotBlank(message = "Item type is required")
    @Size(min = 2, max = 50, message = "Item type must be between 2 and 50 characters")
    private String itemType;

    @NotBlank(message = "Measurement fields (JSON) cannot be empty")
    private String fieldsJson;
}
