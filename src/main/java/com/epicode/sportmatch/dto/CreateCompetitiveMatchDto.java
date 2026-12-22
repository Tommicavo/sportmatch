package com.epicode.sportmatch.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreateCompetitiveMatchDto(
		@NotNull(message = "Pitch is required")
		UUID pitchId,

		@NotNull(message = "Format is required")
		UUID formatId,

		@NotNull(message = "Date and time are required")
		@Future(message = "Date and time must be in the future")
		LocalDateTime dateTime,

		@NotNull(message = "Duration is required")
		@Min(value = 30, message = "A match must last at least 30 minutes")
		@Max(value = 240, message = "A match can last at most 240 minutes")
		Integer durationMinutes,

		@NotNull(message = "Minimum ranking is required")
		@Min(value = 0, message = "Minimum ranking can't be negative")
		Integer minimumRanking,

		@NotNull(message = "Points reward is required")
		@Min(value = 10, message = "Points reward must be at least 10")
		@Max(value = 50, message = "Points reward can be at most 50")
		Integer pointsReward) {
}
