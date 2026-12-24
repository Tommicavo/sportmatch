package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SubmitResultDto(
		@NotNull(message = "Score of team A is required")
		@Min(value = 0, message = "Score can't be negative")
		@Max(value = 200, message = "Score can be at most 200")
		Integer scoreA,

		@NotNull(message = "Score of team B is required")
		@Min(value = 0, message = "Score can't be negative")
		@Max(value = 200, message = "Score can be at most 200")
		Integer scoreB) {
}
