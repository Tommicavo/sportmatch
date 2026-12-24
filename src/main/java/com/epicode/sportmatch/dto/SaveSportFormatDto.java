package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveSportFormatDto(
		@NotBlank(message = "Label is required")
		@Size(max = 20, message = "Label can have at most 20 characters")
		String label,

		@NotNull(message = "Players per team is required")
		@Min(value = 1, message = "A team must have at least 1 player")
		@Max(value = 20, message = "A team can have at most 20 players")
		Integer playersPerTeam,

		@NotNull(message = "Draw allowed is required: true or false")
		Boolean drawAllowed) {
}
