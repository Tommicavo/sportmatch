package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record UpdateMatchDto(
		@NotNull(message = "Date and time are required")
		@Future(message = "Date and time must be in the future")
		LocalDateTime dateTime,

		@NotNull(message = "Duration is required")
		@Min(value = 30, message = "A match must last at least 30 minutes")
		@Max(value = 240, message = "A match can last at most 240 minutes")
		Integer durationMinutes) {
}
