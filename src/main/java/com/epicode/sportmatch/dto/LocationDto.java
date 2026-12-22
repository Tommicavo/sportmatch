package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.Location;

public record LocationDto(String city, String address, double latitude, double longitude) {

	public static LocationDto from(Location location) {
		return new LocationDto(location.getCity(), location.getAddress(), location.getLatitude(),
				location.getLongitude());
	}
}
