package com.epicode.sportmatch.services;

import com.epicode.sportmatch.clients.Coordinates;
import com.epicode.sportmatch.clients.GeocodingClient;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.repositories.LocationRepository;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

	private static final double EARTH_RADIUS_KM = 6371;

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

	public double distanceInKm(double latitude1, double longitude1, double latitude2, double longitude2) {
		double latitudeDistance = Math.toRadians(latitude2 - latitude1);
		double longitudeDistance = Math.toRadians(longitude2 - longitude1);
		double a = Math.pow(Math.sin(latitudeDistance / 2), 2)
				+ Math.cos(Math.toRadians(latitude1)) * Math.cos(Math.toRadians(latitude2))
				* Math.pow(Math.sin(longitudeDistance / 2), 2);
		return EARTH_RADIUS_KM * 2 * Math.asin(Math.sqrt(Math.min(1, a)));
	}

	private Location create(String city, String address) {
		Coordinates coordinates = geocodingClient.geocode(city, address);
		return locationRepository.save(
				new Location(city, address, coordinates.latitude(), coordinates.longitude()));
	}
}
