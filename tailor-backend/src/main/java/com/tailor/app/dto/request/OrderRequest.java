package com.tailor.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequest {

	 @NotNull(message = "Customer ID is required")
	    private Long customerId;

	    private Long measurementId;

	    @NotBlank(message = "Item type cannot be empty")
	    private String itemType;

	    @NotNull(message = "Price is required")
	    @PositiveOrZero(message = "Price must be zero or positive")
	    private Double price;

	    @NotNull(message = "Advance is required")
	    @PositiveOrZero(message = "Advance must be zero or positive")
	    private Double advance;

	    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$",
	            message = "Delivery date must be YYYY-MM-DD")
	    private String deliveryDate;

	    private boolean urgent;
}
