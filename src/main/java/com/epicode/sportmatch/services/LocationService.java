package com.epicode.sportmatch.services;

import com.epicode.sportmatch.clients.Coordinates;
import com.epicode.sportmatch.clients.GeocodingClient;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.repositories.LocationRepository;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

	private final LocationRepository locationRepository;
	private final GeocodingClient geocodingClient;

	public LocationService(LocationRepository locationRepository, GeocodingClient geocodingClient) {
		this.locationRepository = locationRepository;
		this.geocodingClient = geocodingClient;
	}

	public Location findOrCreate(String city, String address) {
		String cleanCity = city.trim();
		String cleanAddress = address.trim();
		return locationRepository.findFirstByCityIgnoreCaseAndAddressIgnoreCase(cleanCity, cleanAddress)
				.orElseGet(() -> create(cleanCity, cleanAddress));
	}

	private Location create(String city, String address) {
		Coordinates coordinates = geocodingClient.geocode(city, address);
		return locationRepository.save(
				new Location(city, address, coordinates.latitude(), coordinates.longitude()));
	}
}
