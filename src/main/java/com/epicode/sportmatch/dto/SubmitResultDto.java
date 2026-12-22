package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.enums.Team;
import jakarta.validation.constraints.NotNull;

public record SubmitResultDto(
		@NotNull(message = "Winning team is required: A or B")
		Team winningTeam) {
}
