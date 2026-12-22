package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record SavePitchDto(
		@NotBlank(message = "Name is required")
		@Size(max = 100, message = "Name can have at most 100 characters")
		String name,

		@NotNull(message = "Sport is required")
		UUID sportId,

		@NotBlank(message = "City is required")
		@Size(max = 100, message = "City can have at most 100 characters")
		String city,

		@NotBlank(message = "Address is required")
		@Size(max = 150, message = "Address can have at most 150 characters")
		String address) {
}
