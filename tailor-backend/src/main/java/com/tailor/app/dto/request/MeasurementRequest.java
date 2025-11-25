package com.tailor.app.dto.request;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MeasurementRequest {

    // BLOUSE, KURTA, SHIRT, LEHENGA, etc.
    private String itemType;

    // JSON string with measurement fields
    // Example: {"shoulder":14,"bust":34}
    private String fieldsJson;
}
