package com.epicode.sportmatch.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

@Entity
@Table(name = "locations", uniqueConstraints = @UniqueConstraint(columnNames = { "city", "address" }))
public class Location {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 100)
	private String city;

	@Column(nullable = false, length = 150)
	private String address;

	@Column(nullable = false)
	private double latitude;

	@Column(nullable = false)
	private double longitude;

	protected Location() {
	}

	public Location(String city, String address, double latitude, double longitude) {
		this.city = city;
		this.address = address;
		this.latitude = latitude;
		this.longitude = longitude;
	}

	public UUID getId() {
		return id;
	}

	public String getCity() {
		return city;
	}

	public String getAddress() {
		return address;
	}

	public double getLatitude() {
		return latitude;
	}

	public double getLongitude() {
		return longitude;
	}
}
