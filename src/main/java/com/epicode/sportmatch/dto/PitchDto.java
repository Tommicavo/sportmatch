package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.Pitch;
import java.util.UUID;

public record PitchDto(
		UUID id,
		String name,
		UUID sportId,
		String sport,
		String businessName,
		LocationDto location) {

	public static PitchDto from(Pitch pitch) {
		return new PitchDto(pitch.getId(), pitch.getName(), pitch.getSport().getId(), pitch.getSport().getLabel(),
				pitch.getManager().getBusinessName(), LocationDto.from(pitch.getLocation()));
	}
}
