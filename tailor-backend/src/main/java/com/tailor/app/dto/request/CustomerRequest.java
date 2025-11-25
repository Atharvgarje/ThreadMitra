package com.tailor.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerRequest {

	@NotBlank(message = "Customer name is required")
	@Size(min = 2, max = 50)
	private String name;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
	private String phone;

	@NotBlank(message = "Address cannot be empty")
	private String address;

}
