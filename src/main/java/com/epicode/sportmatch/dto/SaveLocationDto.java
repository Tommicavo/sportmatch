package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SaveLocationDto(
		@NotBlank(message = "City is required")
		@Size(max = 100, message = "City can have at most 100 characters")
		String city,

		@NotBlank(message = "Address is required")
		@Size(max = 150, message = "Address can have at most 150 characters")
		String address) {
}
