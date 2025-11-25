package com.tailor.app.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class WorkerAssignRequest {
	@NotNull(message = "Worker ID is required")
	private Long workerId;
}
