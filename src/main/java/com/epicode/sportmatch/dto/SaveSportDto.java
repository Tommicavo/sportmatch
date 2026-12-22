package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SaveSportDto(
		@NotBlank(message = "Label is required")
		@Size(max = 50, message = "Label can have at most 50 characters")
		String label) {
}
