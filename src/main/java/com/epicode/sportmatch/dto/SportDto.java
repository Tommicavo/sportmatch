package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.Sport;
import java.util.List;
import java.util.UUID;

public record SportDto(UUID id, String label, List<SportFormatDto> formats) {

	public static SportDto from(Sport sport) {
		List<SportFormatDto> formats = sport.getFormats().stream()
				.map(SportFormatDto::from)
				.toList();
		return new SportDto(sport.getId(), sport.getLabel(), formats);
	}
}
