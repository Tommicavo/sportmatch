package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.SportFormat;
import java.util.UUID;

public record SportFormatDto(UUID id, String label, int playersPerTeam) {

	public static SportFormatDto from(SportFormat format) {
		return new SportFormatDto(format.getId(), format.getLabel(), format.getPlayersPerTeam());
	}
}
