package com.tailor.app.dto.response;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MeasurementResponse {

    private Long id;

    private String itemType;

    private String fieldsJson;

    private String createdAt;
}
